#!/usr/bin/env pwsh

# Build and Run Hotel Management System
param(
    [ValidateSet("build", "run", "clean")]
    [string]$Task = "build"
)

$ProjectRoot = "C:\Users\Turki\OneDrive\Desktop\javaGUI\firstjavaapp\HotelManagement"
$SrcDir = "$ProjectRoot\src\main\java"
$ResourcesDir = "$ProjectRoot\src\main\resources"
$OutDir = "$ProjectRoot\target\classes"
$JavaFXPath = "C:\Users\Turki\OneDrive\Desktop\javafx\lib"
$JavaFXModules = "javafx.controls,javafx.fxml,javafx.graphics"

function Clean {
    Write-Host "Cleaning build directory..." -ForegroundColor Cyan
    if (Test-Path $OutDir) {
        Remove-Item -Recurse -Force $OutDir
    }
    New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
    Write-Host "Clean complete" -ForegroundColor Green
}

function Build {
    Write-Host "Building Hotel Management System..." -ForegroundColor Cyan
    
    New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
    
    $JavaFiles = @(Get-ChildItem -Path $SrcDir -Filter "*.java" -Recurse | ForEach-Object { $_.FullName })
    
    if ($JavaFiles.Count -eq 0) {
        Write-Host "No Java files found!" -ForegroundColor Red
        return $false
    }
    
    Write-Host "Found $($JavaFiles.Count) Java files" -ForegroundColor Yellow
    Write-Host "Compiling with Java 21..." -ForegroundColor Yellow
    
    javac -d $OutDir `
        --module-path $JavaFXPath `
        --add-modules $JavaFXModules `
        -encoding UTF-8 `
        --release 21 `
        $JavaFiles
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Compilation failed!" -ForegroundColor Red
        return $false
    }
    
    Write-Host "Copying resources..." -ForegroundColor Yellow
    Copy-Item -Path "$ResourcesDir\*" -Destination $OutDir -Recurse -Force
    
    Write-Host "Build complete!" -ForegroundColor Green
    return $true
}

function Run {
    if (-not (Build)) {
        return
    }
    
    Write-Host "Running Hotel Management System..." -ForegroundColor Cyan
    
    java --module-path $JavaFXPath `
        --add-modules $JavaFXModules `
        -cp $OutDir `
        hotel.MainApp
}

switch ($Task) {
    "clean" { Clean }
    "build" { Build }
    "run" { Run }
}
