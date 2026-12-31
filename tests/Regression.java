package com.h3vr2mods.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class Regression {
    static File base, dir;
    static File file(String name) { return new File(dir,name); }
    static void check(boolean ok,String s) {
        if(!ok) throw new AssertionError(s);
        System.out.println("PASS "+s);
    }
    static void apply(ModPackage... mods) throws Exception {
        Patcher.apply(base,Arrays.asList(mods),dir,s->{});
    }
    static ModPackage fake(String fields)throws Exception {
        File f=file("fixture.h3mod");
        try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(f))){
            z.putNextEntry(new ZipEntry("mod.json"));
            z.write(("{\"id\":\"fixture\",\"format\":2,"+fields+"}").getBytes("UTF-8"));
        }
        return new ModPackage(f);
    }
    interface Job { void run()throws Exception; }
    static void reject(String s,Job j)throws Exception {
        try{ j.run();throw new AssertionError("unexpected success "+s); }
        catch(IOException expected){System.out.println("PASS "+s+" / "+expected);}
    }
    public static void main(String[] args)throws Exception {
        base=new File(args[0]);
        dir=Files.createTempDirectory("silky-regression").toFile();
        System.out.println("Scratch "+dir);
        ModPackage jug=new ModPackage(new File("app/assets/mods/Mod_Juggernaut.h3mod"));
        ModPackage cursed=new ModPackage(new File("app/assets/mods/Silky-Cursed.h3mod"));
        apply(jug);
        File first=file(Patcher.FIRST),last=file(Patcher.LAST);
        long len=first.length(),time=first.lastModified();
        byte[] tail=Files.readAllBytes(last.toPath());
        reject("empty selection",()->apply());
        reject("invalid zip",()->new ModPackage(last));
        reject("future version",()->apply(fake("\"min_app\":999")));
        reject("missing entry",()->apply(fake("\"bundles\":[{\"name\":\"no\",\"file\":\"none\"}]")));
        reject("duplicate bundle",()->apply(fake("\"bundles\":[{\"name\":\"footlong.base\"}]")));
        File extra=file("footlong.zzzz_silky_cursed.hdog");
        Files.createFile(extra.toPath());
        reject("standalone conflict",()->apply(jug));
        Files.delete(extra.toPath());
        if(args.length>1)reject("UwU overlap",()->apply(new ModPackage(new File(args[1])),cursed));
        check(first.length()==len&&first.lastModified()==time&&Arrays.equals(tail,Files.readAllBytes(last.toPath())),"old selection retained");
        check(!file(Patcher.FIRST+".tmp").exists()&&!file(Patcher.LAST+".tmp").exists(),"temporary files cleaned");
        Files.move(first.toPath(),file(Patcher.LEGACY_FIRST).toPath());
        reject("partial legacy pair",()->apply(jug));
        Files.move(last.toPath(),file(Patcher.LEGACY_LAST).toPath());
        apply(cursed);
        try(Hdog h=new Hdog(first);Hdog prev=new Hdog(file(Patcher.LEGACY_FIRST));Hdog end=new Hdog(last)){
            check(Arrays.equals(h.read(Patcher.CORE),prev.read(Patcher.CORE)),"legacy core preserved");
            check(h.manifest().equals(end.manifest())&&h.entries.size()==255,"Cursed over legacy / 253 bundles");
        }
        Patcher.uninstall(dir);
        check(!first.exists()&&!last.exists()&&file(Patcher.LEGACY_FIRST).length()==len&&Arrays.equals(tail,Files.readAllBytes(file(Patcher.LEGACY_LAST).toPath())),"uninstall scoped to fork");
        for(File f:dir.listFiles())Files.delete(f.toPath());
        Files.delete(dir.toPath());
    }
}
