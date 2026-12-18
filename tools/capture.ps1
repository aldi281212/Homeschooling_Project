# Captures a window (or the full screen) to a PNG file.
# Usage: .\capture.ps1 -Path out.png -ProcessName netbeans64
#        .\capture.ps1 -Path out.png -FullScreen
param(
    [Parameter(Mandatory = $true)][string]$Path,
    [string]$ProcessName,
    [string]$TitleLike,
    [switch]$FullScreen
)

Add-Type -AssemblyName System.Drawing

Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32Capture {
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out RECT rect);
    [DllImport("dwmapi.dll")] public static extern int DwmGetWindowAttribute(IntPtr hWnd, int attribute, out RECT value, int size);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
}
"@

function Get-WindowBounds($handle) {
    $rect = New-Object Win32Capture+RECT
    # DWMWA_EXTENDED_FRAME_BOUNDS = 9, gives the visible frame without the invisible resize border.
    if ((New-Object Win32Capture).GetType()) { }
    $result = [Win32Capture]::DwmGetWindowAttribute($handle, 9, [ref]$rect, 16)
    if ($result -ne 0) { [void][Win32Capture]::GetWindowRect($handle, [ref]$rect) }
    return $rect
}

if ($FullScreen) {
    $bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
    Add-Type -AssemblyName System.Windows.Forms
    $bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
    $rectangle = New-Object System.Drawing.Rectangle($bounds.X, $bounds.Y, $bounds.Width, $bounds.Height)
} else {
    $candidate = $null
    if ($ProcessName) {
        $candidate = Get-Process -Name $ProcessName -ErrorAction SilentlyContinue |
            Where-Object { $_.MainWindowHandle -ne 0 } |
            Sort-Object -Property @{ Expression = { $_.MainWindowTitle } } -Descending |
            Select-Object -First 1
    }
    if (-not $candidate -and $TitleLike) {
        $candidate = Get-Process -ErrorAction SilentlyContinue |
            Where-Object { $_.MainWindowTitle -like "*$TitleLike*" } |
            Select-Object -First 1
    }
    if (-not $candidate) { Write-Error "No window matched."; exit 1 }

    $handle = $candidate.MainWindowHandle
    [void][Win32Capture]::ShowWindow($handle, 9)   # SW_RESTORE
    [void][Win32Capture]::SetForegroundWindow($handle)
    Start-Sleep -Milliseconds 700

    $rect = Get-WindowBounds $handle
    $rectangle = New-Object System.Drawing.Rectangle($rect.Left, $rect.Top, ($rect.Right - $rect.Left), ($rect.Bottom - $rect.Top))
    Write-Output ("Capturing '{0}' at {1},{2} {3}x{4}" -f $candidate.MainWindowTitle, $rectangle.X, $rectangle.Y, $rectangle.Width, $rectangle.Height)
}

$image = New-Object System.Drawing.Bitmap($rectangle.Width, $rectangle.Height)
$graphics = [System.Drawing.Graphics]::FromImage($image)
$graphics.CopyFromScreen($rectangle.X, $rectangle.Y, 0, 0, $rectangle.Size)
$graphics.Dispose()

$directory = Split-Path -Parent $Path
if ($directory -and -not (Test-Path $directory)) { New-Item -ItemType Directory -Path $directory -Force | Out-Null }
$image.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
$image.Dispose()
Write-Output ("Saved {0} ({1} bytes)" -f (Resolve-Path $Path), (Get-Item $Path).Length)
