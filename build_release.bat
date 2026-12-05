@echo off
title DevToggle - Automated Release Builder
cls
echo ==========================================================
echo            DEVTOGGLE - AUTOMATED RELEASE BUILDER
echo ==========================================================
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build_release.ps1"
echo.
pause >nul
