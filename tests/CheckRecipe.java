package com.h3vr2mods.core;

import java.io.*;
import java.util.*;

public final class CheckRecipe {
    public static void main(String[] args)throws Exception {
        ModPackage m=new ModPackage(new File(args[0]));
        int changes=0, bundles=0;
        try(Hdog first=new Hdog(new File(args[1],Patcher.FIRST));
            Hdog last=new Hdog(new File(args[1],Patcher.LAST))) {
            if(!first.manifest().equals(last.manifest()))throw new IOException("Manifest mismatch");
            if(!first.entries.get(0).name.equals("manifest") || first.entries.get(0).offset!=5 ||
               !first.entries.get(1).name.equals(Patcher.CORE)) throw new IOException("Wrong pack order");
            Map<String,Object> mapping=Json.obj(last.manifest().get("AssetToBundleMap"));
            for(Object item: Json.arr(m.meta.get("bundles"))){
                var b=Json.obj(item);
                String name=(String)b.get("name");
                for(Object g:Json.arr(b.get("guids")))if(!name.equals(mapping.get(g)))throw new IOException("GUID "+g);
                var sf=SerializedFile.read(UnityBundle.read(first.read(name)).node(null).data);
                for(Object action:Json.arr(b.get("edit"))){
                    var part=Json.obj(action);
                    Object tree=sf.readTree(sf.byId.get(part.get("path")));
                    for(Object edit:Json.arr(part.get("edits"))){
                        var e=Json.obj(edit);
                        Object value=Ops.get(tree,Json.arr(e.get("path")));
                        if(!value.equals(e.get("set")))throw new IOException(name+" "+e.get("path"));
                        changes++;
                    }
                }
                bundles++;
            }
        }
        if(bundles!=253||changes==0)throw new AssertionError();
        System.out.println("PASS "+bundles+" bundles, all mappings, "+changes+" exact edits");
    }
}
