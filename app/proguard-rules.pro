# JNI static native methods must retain exact names.
-keep class ru.jeronimo701.webshelf.BraveNative { *; }
-keep class ru.jeronimo701.webshelf.MainActivity { public <init>(); *; }
-keep class ru.jeronimo701.webshelf.LoyaltyActivity { public <init>(); *; }
-keep class ru.jeronimo701.webshelf.LoyaltyBackupActivity { public <init>(); *; }
-keep class ru.jeronimo701.webshelf.VaultEditorActivity { public <init>(); *; }
-keep class ru.jeronimo701.webshelf.VaultTransferActivity { public <init>(); *; }
-keep class ru.jeronimo701.webshelf.UnifiedBackupActivity { public <init>(); *; }

-keep class ru.jeronimo701.webshelf.BankActivity { public <init>(); *; }

-keep class ru.jeronimo701.webshelf.DownloadService { public <init>(); *; }
