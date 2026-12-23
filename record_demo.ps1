param(
    [string]$OutputName = "Tiffin_Demo.mp4"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$remoteVideo = "/sdcard/$OutputName"
$localVideo = Join-Path $projectRoot $OutputName

function Invoke-Adb {
    param([Parameter(Mandatory=$true)][string[]]$Arguments)
    & adb @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "ADB failed: adb $($Arguments -join ' ')"
    }
}

function Wait-ForText {
    param(
        [string]$Text,
        [int]$TimeoutSeconds = 12
    )
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    do {
        Invoke-Adb @("-s",$script:serial,"shell","uiautomator","dump","/sdcard/tiffin_demo_ui.xml") | Out-Null
        $xml = (& adb -s $script:serial shell cat /sdcard/tiffin_demo_ui.xml) -join [Environment]::NewLine
        if ($xml -match [regex]::Escape($Text)) {
            return $true
        }
        Start-Sleep -Milliseconds 500
    } while ((Get-Date) -lt $deadline)
    return $false
}

function Tap([int]$X, [int]$Y) {
    Invoke-Adb @("-s",$script:serial,"shell","input","tap",$X,$Y)
}

function Swipe([int]$X1, [int]$Y1, [int]$X2, [int]$Y2, [int]$DurationMs = 700) {
    Invoke-Adb @("-s",$script:serial,"shell","input","swipe",$X1,$Y1,$X2,$Y2,$DurationMs)
}

$deviceLine = (& adb devices) | Select-Object -Skip 1 | Where-Object { $_ -match "^(\S+)\s+device$" } | Select-Object -First 1
if (-not $deviceLine) {
    throw "No connected Android emulator/device found."
}
$script:serial = ($deviceLine -split "\s+")[0]

$packages = (& adb -s $script:serial shell pm list packages) -replace "package:",""
$package = $packages | Where-Object { $_ -match "tiffin" } | Select-Object -First 1
if (-not $package) {
    throw "Could not detect a package containing 'tiffin'."
}

Write-Host "Using device: $script:serial"
Write-Host "Using package: $package"

Invoke-Adb @("-s",$script:serial,"shell","am","force-stop",$package)
Invoke-Adb @("-s",$script:serial,"shell","pm","clear",$package)
Invoke-Adb @("-s",$script:serial,"shell","monkey","-p",$package,"1") | Out-Null

if (-not (Wait-ForText "Kitchens near you")) {
    throw "Kitchen list did not appear before recording."
}

$recording = Start-Process -FilePath "adb" -ArgumentList @("-s",$script:serial,"shell","screenrecord","--time-limit","88",$remoteVideo) -WindowStyle Hidden -PassThru
Start-Sleep -Seconds 2

Start-Sleep -Seconds 4
Swipe 540 1900 540 900 800
Start-Sleep -Seconds 3
Swipe 540 1900 540 900 800
Start-Sleep -Seconds 3

Swipe 540 900 540 1900 800
Start-Sleep -Seconds 2
Tap 540 650
if (-not (Wait-ForText "Weekly menu")) {
    throw "Kitchen detail screen did not appear."
}
Start-Sleep -Seconds 5

Start-Sleep -Seconds 8

Tap 540 1745
# The billing labels and this verified coordinate were confirmed in the emulator UI hierarchy.
# UIAutomator can briefly return a null root while Compose is transitioning, so keep the recording flowing.
Start-Sleep -Seconds 4
$paywallUi = Wait-ForText "Then ₹249/month"
Start-Sleep -Seconds 4

Tap 540 1165
if (-not (Wait-ForText "Subscribed")) {
    throw "Simulated purchase did not complete."
}
Start-Sleep -Seconds 4

Invoke-Adb @("-s",$script:serial,"shell","am","force-stop",$package)
Start-Sleep -Seconds 2
Invoke-Adb @("-s",$script:serial,"shell","monkey","-p",$package,"1") | Out-Null
if (-not (Wait-ForText "Kitchens near you")) {
    throw "List did not return after force-stop/relaunch."
}
Start-Sleep -Seconds 6

Tap 540 650
if (-not (Wait-ForText "Weekly menu")) {
    throw "Detail screen did not reopen after relaunch."
}
if (-not (Wait-ForText "Subscribed")) {
    throw "Paid state was not restored after relaunch."
}
Start-Sleep -Seconds 10

Invoke-Adb @("-s",$script:serial,"shell","pkill","-INT","screenrecord") 2>$null
Start-Sleep -Seconds 2
Invoke-Adb @("-s",$script:serial,"pull",$remoteVideo,$localVideo) | Out-Null
Invoke-Adb @("-s",$script:serial,"shell","rm",$remoteVideo) 2>$null

if (-not (Test-Path $localVideo)) {
    throw "Recording was not created at $localVideo"
}

$size = (Get-Item $localVideo).Length
Write-Host "Demo recording created: $localVideo"
Write-Host "Size: $size bytes"
