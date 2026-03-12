package com.howlstudio.inventorybackup;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** InventoryBackup — Save and restore inventory snapshots. Staff can save/load for any player. */
public final class InventoryBackupPlugin extends JavaPlugin {
    private BackupManager mgr;
    public InventoryBackupPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[InvBackup] Loading...");
        mgr=new BackupManager(getDataDirectory());
        CommandManager.get().register(mgr.getSaveInvCommand());
        CommandManager.get().register(mgr.getRestoreInvCommand());
        CommandManager.get().register(mgr.getListInvCommand());
        System.out.println("[InvBackup] Ready. "+mgr.getBackupCount()+" snapshots.");
    }
    @Override protected void shutdown(){if(mgr!=null)mgr.save();System.out.println("[InvBackup] Stopped.");}
}
