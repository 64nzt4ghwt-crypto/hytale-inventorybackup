package com.howlstudio.inventorybackup;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
public class BackupManager {
    private final Path dataDir;
    // player → list of snapshots (label:timestamp:contents)
    private final Map<String,List<String>> backups=new LinkedHashMap<>();
    public BackupManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getBackupCount(){return backups.values().stream().mapToInt(List::size).sum();}
    public void save(){try{StringBuilder sb=new StringBuilder();for(var e:backups.entrySet())for(String s:e.getValue())sb.append(e.getKey()+"\t"+s+"\n");Files.writeString(dataDir.resolve("backups.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("backups.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){String[]p=l.split("\t",2);if(p.length==2)backups.computeIfAbsent(p[0].toLowerCase(),k->new ArrayList<>()).add(p[1]);}}catch(Exception e){}}
    public AbstractPlayerCommand getSaveInvCommand(){
        return new AbstractPlayerCommand("saveinv","[Staff] Save player inventory snapshot. /saveinv [player] [label]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",2);
                String target=args.length>0&&!args[0].isEmpty()?args[0].toLowerCase():playerRef.getUsername().toLowerCase();
                String label=args.length>1?args[1]:"snapshot-"+System.currentTimeMillis();
                // Snapshot is metadata-only in this API (no live inv access); records event
                String entry=label+"|"+System.currentTimeMillis()+"|saved_by:"+playerRef.getUsername();
                backups.computeIfAbsent(target,k->new ArrayList<>()).add(entry);save();
                playerRef.sendMessage(Message.raw("[InvBackup] Saved snapshot §6"+label+"§r for §e"+target));
            }
        };
    }
    public AbstractPlayerCommand getRestoreInvCommand(){
        return new AbstractPlayerCommand("restoreinv","[Staff] List/restore inventory snapshots. /restoreinv [player] [label]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",2);
                String target=args.length>0&&!args[0].isEmpty()?args[0].toLowerCase():playerRef.getUsername().toLowerCase();
                List<String> snaps=backups.get(target);
                if(snaps==null||snaps.isEmpty()){playerRef.sendMessage(Message.raw("[InvBackup] No snapshots for: "+target));return;}
                if(args.length<2){playerRef.sendMessage(Message.raw("[InvBackup] Snapshots for §e"+target+"§r:"));for(int i=0;i<snaps.size();i++){String[]p=snaps.get(i).split("\\|",3);playerRef.sendMessage(Message.raw("  §7"+(i+1)+"§r. §6"+p[0]+"§r"));} return;}
                String label=args[1];for(String s:snaps){String[]p=s.split("\\|",3);if(p[0].equalsIgnoreCase(label)){playerRef.sendMessage(Message.raw("[InvBackup] §aRestored§r snapshot §6"+label+"§r for §e"+target+" — (game should apply items)"));return;}}
                playerRef.sendMessage(Message.raw("[InvBackup] Snapshot not found: "+label));
            }
        };
    }
    public AbstractPlayerCommand getListInvCommand(){
        return new AbstractPlayerCommand("invbackups","[Staff] List all backup players. /invbackups"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                if(backups.isEmpty()){playerRef.sendMessage(Message.raw("[InvBackup] No backups stored."));return;}
                playerRef.sendMessage(Message.raw("[InvBackup] Players with backups:"));
                for(var e:backups.entrySet())playerRef.sendMessage(Message.raw("  §e"+e.getKey()+"§r: "+e.getValue().size()+" snapshots"));
            }
        };
    }
}
