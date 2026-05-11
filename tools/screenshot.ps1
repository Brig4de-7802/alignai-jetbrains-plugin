# Screen capture helper.
# Usage:
#   pwsh -File screenshot.ps1 -OutPath shot1.png -WindowTitleLike "alignai-test-sample" -ScreenIndex 1
#   pwsh -File screenshot.ps1 -OutPath shot1.png -AllScreens
#   pwsh -File screenshot.ps1 -OutPath shot1.png            (primary screen)
param(
    [Parameter(Mandatory=$true)][string]$OutPath,
    [string]$WindowTitleLike = "",
    [int]$DelaySeconds = 3,
    [switch]$AllScreens,
    [int]$ScreenIndex = -1,
    [switch]$ListScreens
)

Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

if ($ListScreens) {
    $i = 0
    foreach ($s in [System.Windows.Forms.Screen]::AllScreens) {
        Write-Host "[$i] $($s.DeviceName) primary=$($s.Primary) bounds=$($s.Bounds)"
        $i++
    }
    return
}

if ($WindowTitleLike) {
    Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32 {
    [DllImport("user32.dll")]
    public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")]
    public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
}
"@
    $matches = Get-Process | Where-Object { $_.MainWindowTitle -like "*$WindowTitleLike*" -and $_.MainWindowHandle -ne 0 }
    if ($matches) {
        $target = $matches | Select-Object -First 1
        Write-Host "Activating: $($target.MainWindowTitle)"
        [Win32]::ShowWindow($target.MainWindowHandle, 9) | Out-Null
        [Win32]::SetForegroundWindow($target.MainWindowHandle) | Out-Null
        Start-Sleep -Milliseconds 800
    } else {
        Write-Host "No window matching '*$WindowTitleLike*'"
    }
}

if ($DelaySeconds -gt 0) {
    for ($i = $DelaySeconds; $i -gt 0; $i--) {
        Write-Host "  $i..."
        Start-Sleep -Seconds 1
    }
}

if ($AllScreens) {
    $b = [System.Windows.Forms.SystemInformation]::VirtualScreen
    $bitmap = New-Object System.Drawing.Bitmap $b.Width, $b.Height
    $g = [System.Drawing.Graphics]::FromImage($bitmap)
    $g.CopyFromScreen($b.Location, [System.Drawing.Point]::Empty, $b.Size)
} elseif ($ScreenIndex -ge 0) {
    $screens = [System.Windows.Forms.Screen]::AllScreens
    if ($ScreenIndex -ge $screens.Length) { throw "ScreenIndex $ScreenIndex out of range (have $($screens.Length))" }
    $b = $screens[$ScreenIndex].Bounds
    $bitmap = New-Object System.Drawing.Bitmap $b.Width, $b.Height
    $g = [System.Drawing.Graphics]::FromImage($bitmap)
    $g.CopyFromScreen($b.Location, [System.Drawing.Point]::Empty, $b.Size)
} else {
    $b = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
    $bitmap = New-Object System.Drawing.Bitmap $b.Width, $b.Height
    $g = [System.Drawing.Graphics]::FromImage($bitmap)
    $g.CopyFromScreen($b.Location, [System.Drawing.Point]::Empty, $b.Size)
}

$dir = Split-Path -Parent $OutPath
if ($dir -and -not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
$bitmap.Save($OutPath, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bitmap.Dispose()
Write-Host "Saved: $OutPath"
