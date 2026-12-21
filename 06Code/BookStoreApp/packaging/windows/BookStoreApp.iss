; Inno Setup 6/7 - abrir este archivo en Inno Setup Compiler y pulsar Run (F9)
; Antes ejecutar packaging\build-windows.bat (genera build\dist\BookStoreApp con Java incluido)
#define MyAppName "BookStoreApp"
#define MyAppVersion "1.0.0"
#define MyAppExe "BookStoreApp.exe"

[Setup]
AppId={{B7D1C3A2-5E4F-4A8B-9C21-0B00C5A7E001}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher=ESPE
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
OutputDir=..\..\build\installer
OutputBaseFilename=BookStoreApp-Setup-{#MyAppVersion}
SetupIconFile=icon.ico
UninstallDisplayIcon={app}\{#MyAppExe}
Compression=lzma2
SolidCompression=yes
ArchitecturesInstallIn64BitMode=x64compatible
WizardStyle=modern
DisableProgramGroupPage=yes

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "desktopicon"; Description: "Crear un acceso directo en el escritorio"; Flags: unchecked

[Files]
Source: "..\..\build\dist\BookStoreApp\*"; DestDir: "{app}"; Flags: recursesubdirs createallsubdirs ignoreversion

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\{#MyAppExe}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExe}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExe}"; Description: "Abrir {#MyAppName}"; Flags: nowait postinstall skipifsilent

; --- OPCIONAL: variables de entorno (solo si quieres otra base de datos) ---
; [Registry]
; Root: HKCU; Subkey: "Environment"; ValueType: string; ValueName: "MONGODB_URI"; ValueData: "mongodb+srv://usuario:clave@cluster/"; Flags: preservestringtype
