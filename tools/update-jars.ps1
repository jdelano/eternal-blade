# Puts the newest Iron Vault, Storms and Eternal Blade Core jars into the pack on a Windows PC, straight from the
# "downloads" branch of each one's GitHub repository, and the pack's loading screen from this repository's main branch.
# For players' PCs: it needs no git, Java or GitHub account.
#
# The first time, paste this into PowerShell:
#
#   irm https://raw.githubusercontent.com/jdelano/eternal-blade/main/tools/update-jars.ps1 | iex
#
# That updates the pack and leaves an "Update Eternal Blade" icon on the desktop, which does it again when it's
# double-clicked. Close Minecraft first. With more than one install of the pack, it asks which to update every time.
#
# A file is replaced when GitHub's copy differs, even under the same version number. Every download is checked before any
# file in the pack changes, and the files it replaces go to the pack's mods-removed folder, not the trash. It touches
# nothing else: when the pack's other mods or settings change, they still have to be copied over (update-profile.sh does
# it all, on a PC that has this repository).
#
# Written for the PowerShell 5.1 that comes with Windows. Keep this file plain ASCII: 5.1 misreads anything else.

& {
    $ErrorActionPreference = 'Stop'
    # The progress bar makes 5.1's downloads many times slower.
    $ProgressPreference = 'SilentlyContinue'
    [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12

    $owner = 'jdelano'
    # Each repository, what its jars' names start with, and what to call it.
    $mods = @(
        @{ Repo = 'ironvault'; Prefix = 'ironvault-'; Name = 'Iron Vault' },
        @{ Repo = 'storms'; Prefix = 'storms-'; Name = 'Storms' },
        @{ Repo = 'eternal-blade'; Prefix = 'eternalblade-'; Name = 'Eternal Blade Core' }
    )
    # The folder in the pack with the loading screen: its picture, which the title screen and the world loading screens show
    # too, and the theme that says how to draw it.
    $loadingFolder = 'config/fml'
    $source = "https://raw.githubusercontent.com/$owner/eternal-blade/main/tools"
    $appFolder = [IO.Path]::Combine([Environment]::GetFolderPath('LocalApplicationData'), 'Eternal Blade Updater')
    $script = [IO.Path]::Combine($appFolder, 'update-jars.ps1')
    $icon = [IO.Path]::Combine($appFolder, 'update-jars.ico')
    $remembered = [IO.Path]::Combine($appFolder, 'pack-folder.txt')
    # Set when it runs from the icon's file, empty when it was pasted.
    $fromIcon = [bool]$PSCommandPath

    # What git calls a file with these contents, which is how GitHub's list of files identifies each one.
    function Get-BlobId([string]$path) {
        $bytes = [IO.File]::ReadAllBytes($path)
        $head = [Text.Encoding]::ASCII.GetBytes("blob $($bytes.Length)`0")
        $sha = [Security.Cryptography.SHA1]::Create()
        [void]$sha.TransformBlock($head, 0, $head.Length, $head, 0)
        [void]$sha.TransformFinalBlock($bytes, 0, $bytes.Length)
        return -join ($sha.Hash | ForEach-Object { $_.ToString('x2') })
    }

    # Text that sorts versions in order: numbers compare as numbers, and 0.5.0 comes after 0.5.0-beta.13.
    function Get-VersionKey([string]$version) {
        $core, $pre = $version -split '-', 2
        $key = -join ($core -split '\.' | ForEach-Object { $_.PadLeft(9, '0') })
        $key = $key.PadRight(36, '0')
        if (-not $pre) { return $key + 'z' }
        return $key + 'a' + (-join ($pre -split '\.' | ForEach-Object { if ($_ -match '^\d+$') { $_.PadLeft(9, '0') } else { $_ } }))
    }

    # The newest jar on a repository's downloads branch: its name and its ID.
    function Get-NewestJar($mod) {
        try {
            $list = Invoke-RestMethod -UseBasicParsing -Uri "https://api.github.com/repos/$owner/$($mod.Repo)/git/trees/downloads"
        } catch {
            throw "Couldn't get the list of $($mod.Name) versions from GitHub. Check the internet connection. If that's fine, GitHub limits how often one house can ask: try again in an hour. ($($_.Exception.Message))"
        }
        $best = $null
        $bestKey = ''
        foreach ($file in $list.tree) {
            if ($file.path -notmatch ('^' + [regex]::Escape($mod.Prefix) + '(\d+(?:\.\d+)*(?:-[0-9A-Za-z.]+)?)\.jar$')) { continue }
            $key = Get-VersionKey $Matches[1]
            if (-not $best -or [string]::CompareOrdinal($key, $bestKey) -gt 0) { $best = $file; $bestKey = $key }
        }
        if (-not $best) { throw "There's no $($mod.Name) jar on GitHub." }
        return $best
    }

    # The loading screen's files on GitHub: the name, path and ID of each.
    function Get-LoadingScreen {
        try {
            $list = Invoke-RestMethod -UseBasicParsing -Uri "https://api.github.com/repos/$owner/eternal-blade/contents/${loadingFolder}?ref=main"
        } catch {
            throw "Couldn't get the loading screen from GitHub, so nothing was changed. Try again in an hour. ($($_.Exception.Message))"
        }
        return @($list | ForEach-Object { $_ } | Where-Object { $_.type -eq 'file' })
    }

    # Downloads a file from a branch and checks it's the one GitHub listed, by its ID. The ordinary address can lag a few
    # minutes behind a file that was just replaced, so if it does, this asks for the exact file by its ID.
    function Save-File([string]$repo, [string]$branch, [string]$path, [string]$id, [string]$to) {
        Invoke-WebRequest -UseBasicParsing -Uri "https://raw.githubusercontent.com/$owner/$repo/$branch/$path" -OutFile $to
        if ((Get-BlobId $to) -eq $id) { return }
        Invoke-WebRequest -UseBasicParsing -Uri "https://api.github.com/repos/$owner/$repo/git/blobs/$id" -Headers @{ Accept = 'application/vnd.github.raw' } -OutFile $to
        if ((Get-BlobId $to) -ne $id) { throw "$path didn't download properly, so nothing was changed. Try again in a few minutes." }
    }

    # The jars of one of the mods that a mods folder holds now.
    function Get-Installed([string]$modsFolder, $mod) {
        return @(Get-ChildItem -LiteralPath $modsFolder -File | Where-Object { $_.Name -match ('^' + [regex]::Escape($mod.Prefix) + '\d.*\.jar$') })
    }

    # The mods folder in what someone pasted: the pack's folder or the mods folder itself. Nothing if it's neither.
    function Resolve-ModsFolder([string]$path) {
        $path = "$path".Trim().Trim('"').TrimEnd('\', '/')
        if (-not $path) { return $null }
        $inside = [IO.Path]::Combine($path, 'mods')
        if ([IO.Directory]::Exists($inside)) { return $inside }
        if ([IO.Directory]::Exists($path) -and [IO.Path]::GetFileName($path) -eq 'mods') { return $path }
        return $null
    }

    # When the pack with this mods folder was last played, going by its game log.
    function Get-LastPlayed([string]$modsFolder) {
        $log = [IO.Path]::Combine([IO.Path]::GetDirectoryName($modsFolder), 'logs', 'latest.log')
        if (-not [IO.File]::Exists($log)) { return 'never played' }
        return 'last played ' + [IO.File]::GetLastWriteTime($log).ToString('yyyy-MM-dd HH:mm')
    }

    # The pack's mods folder: that of the CurseForge profile that has Eternal Blade Core in it. Looks again every time, as
    # a new install of the pack is a new profile beside the old one. Asks if there's none, or more than one. The folder
    # used last time only says where else to look, for a CurseForge that keeps its profiles somewhere unusual.
    function Find-ModsFolder {
        $places = @($HOME, [Environment]::GetFolderPath('MyDocuments'), [IO.Path]::Combine($HOME, 'Documents')) |
            Where-Object { $_ } | ForEach-Object { [IO.Path]::Combine($_, 'curseforge', 'minecraft', 'Instances') }
        $known = $null
        if ([IO.File]::Exists($remembered)) { $known = Resolve-ModsFolder ([IO.File]::ReadAllText($remembered)) }
        if ($known) { $places = @($places) + [IO.Path]::GetDirectoryName([IO.Path]::GetDirectoryName($known)) }
        $found = @()
        foreach ($instances in $places | Select-Object -Unique) {
            if (-not $instances -or -not [IO.Directory]::Exists($instances)) { continue }
            foreach ($pack in [IO.Directory]::GetDirectories($instances)) {
                $folder = [IO.Path]::Combine($pack, 'mods')
                if ([IO.Directory]::Exists($folder) -and (Get-Installed $folder $mods[2]).Count -gt 0 -and $found -notcontains $folder) { $found += $folder }
            }
        }
        if ($found.Count -eq 0 -and $known) { return $known }
        if ($found.Count -eq 1) { return $found[0] }
        if ($found.Count -gt 1) {
            Write-Host "There's more than one Eternal Blade install here:"
            for ($i = 0; $i -lt $found.Count; $i++) {
                Write-Host "  $($i + 1). $([IO.Path]::GetFileName([IO.Path]::GetDirectoryName($found[$i]))) ($(Get-LastPlayed $found[$i]))"
            }
            while ($true) {
                $answer = "$(Read-Host 'Type the number of the one to update')".Trim()
                if ($answer -match '^\d{1,3}$' -and [int]$answer -ge 1 -and [int]$answer -le $found.Count) { return $found[[int]$answer - 1] }
            }
        }
        Write-Host "Couldn't find the pack by itself. In the CurseForge app, open The Eternal Blade, click the ... menu, then"
        Write-Host "Open Folder. Click the address bar at the top of that window, copy it, and paste it here (right-click pastes)."
        for ($tries = 0; $tries -lt 5; $tries++) {
            $folder = Resolve-ModsFolder (Read-Host "The pack's folder")
            if ($folder) { return $folder }
            Write-Host "That folder has no mods folder in it."
        }
        throw "Couldn't find the pack's folder."
    }

    # Whether something, such as a running game, has a file open.
    function Test-InUse([string]$path) {
        try {
            [IO.File]::Open($path, 'Open', 'Read', 'None').Dispose()
            return $false
        } catch [IO.IOException] { return $true } catch [UnauthorizedAccessException] { return $true }
    }

    function Update-Jars {
        $modsFolder = Find-ModsFolder
        $packFolder = [IO.Path]::GetDirectoryName($modsFolder)
        [void][IO.Directory]::CreateDirectory($appFolder)
        [IO.File]::WriteAllText($remembered, $packFolder)
        Write-Host "Updating $packFolder"
        $temp = [IO.Path]::Combine([IO.Path]::GetTempPath(), 'eternal-blade-' + [Guid]::NewGuid().ToString('N'))
        [void][IO.Directory]::CreateDirectory($temp)
        try {
            # Fetch and check everything first, then change the pack.
            $changes = @()
            foreach ($mod in $mods) {
                $jar = Get-NewestJar $mod
                $old = @(Get-Installed $modsFolder $mod)
                if ($old.Count -eq 1 -and $old[0].Name -eq $jar.path -and (Get-BlobId $old[0].FullName) -eq $jar.sha) {
                    Write-Host "  $($mod.Name) is up to date ($($jar.path))"
                    continue
                }
                Write-Host "  Downloading $($jar.path)..."
                $new = [IO.Path]::Combine($temp, $jar.path)
                Save-File $mod.Repo 'downloads' $jar.path $jar.sha $new
                $changes += @{ What = $mod.Name; Name = $jar.path; New = $new; Old = $old; Folder = $modsFolder }
            }
            $folder = [IO.Path]::Combine($packFolder, $loadingFolder.Replace('/', [string][IO.Path]::DirectorySeparatorChar))
            $current = $true
            foreach ($file in Get-LoadingScreen) {
                $have = [IO.Path]::Combine($folder, $file.name)
                $old = @()
                if ([IO.File]::Exists($have)) {
                    if ((Get-BlobId $have) -eq $file.sha) { continue }
                    $old = @(Get-Item -LiteralPath $have)
                }
                $current = $false
                Write-Host "  Downloading $($file.name)..."
                $new = [IO.Path]::Combine($temp, $file.name)
                Save-File 'eternal-blade' 'main' $file.path $file.sha $new
                $changes += @{ What = 'Loading screen'; Name = $file.name; New = $new; Old = $old; Folder = $folder }
            }
            if ($current) { Write-Host '  The loading screen is up to date' }
            if ($changes.Count -eq 0) { return }
            foreach ($change in $changes) {
                foreach ($file in $change.Old) {
                    if (Test-InUse $file.FullName) { throw "$($file.Name) is in use, so nothing was changed. Close Minecraft and try again." }
                }
            }
            $removed = [IO.Path]::Combine($packFolder, 'mods-removed', (Get-Date -Format 'yyyy-MM-dd_HHmmss'))
            foreach ($change in $changes) {
                foreach ($file in $change.Old) {
                    [void][IO.Directory]::CreateDirectory($removed)
                    [IO.File]::Move($file.FullName, [IO.Path]::Combine($removed, $file.Name))
                }
                [void][IO.Directory]::CreateDirectory($change.Folder)
                [IO.File]::Copy($change.New, [IO.Path]::Combine($change.Folder, $change.Name))
                $was = ($change.Old | ForEach-Object { $_.Name }) -join ', '
                if ($was -eq $change.Name) { $was = 'an earlier version of it' }
                if ($was) { Write-Host "  $($change.What): $($change.Name) (was $was)" -ForegroundColor Green }
                else { Write-Host "  $($change.What): $($change.Name)" -ForegroundColor Green }
            }
        } finally {
            [IO.Directory]::Delete($temp, $true)
        }
    }

    # Keeps the icon's copy of this script current. Pasting the command also puts the icon on the desktop.
    function Install-Icon {
        [void][IO.Directory]::CreateDirectory($appFolder)
        $text = [string](Invoke-RestMethod -UseBasicParsing -Uri "$source/update-jars.ps1")
        if ($text -notmatch 'function Update-Jars') { throw 'GitHub sent something else in place of the script.' }
        [IO.File]::WriteAllText($script, $text)
        if ($fromIcon) { return }
        Invoke-WebRequest -UseBasicParsing -Uri "$source/update-jars.ico" -OutFile $icon
        $link = (New-Object -ComObject WScript.Shell).CreateShortcut([IO.Path]::Combine([Environment]::GetFolderPath('Desktop'), 'Update Eternal Blade.lnk'))
        $link.TargetPath = [IO.Path]::Combine($env:SystemRoot, 'System32\WindowsPowerShell\v1.0\powershell.exe')
        $link.Arguments = "-NoProfile -ExecutionPolicy Bypass -File `"$script`""
        $link.IconLocation = "$icon,0"
        $link.WorkingDirectory = $appFolder
        $link.Description = 'Gets the newest Iron Vault, Storms and Eternal Blade Core jars, and the loading screen'
        $link.Save()
        Write-Host 'From now on, double-click "Update Eternal Blade" on the desktop to do this again.'
    }

    try {
        Update-Jars
        Write-Host "Done. Everyone who plays together, the host too, needs the same jars." -ForegroundColor Green
    } catch {
        Write-Host $_.Exception.Message -ForegroundColor Red
    }
    try { Install-Icon } catch { Write-Host "(Couldn't update the desktop icon: $($_.Exception.Message))" -ForegroundColor Yellow }
    if ($fromIcon) { [void](Read-Host 'Press Enter to close') }
}
