package com.h3vr2mods.manager;
import com.h3vr2mods.core.ModPackage;
import java.nio.file.*;
class CatalogCheck {
 public static void main(String[] args)throws Exception{
  Catalog catalog=Catalog.fetch(Catalog.DEFAULT_URL);
  if(catalog.mods.isEmpty())throw new AssertionError("No mods");
  for(Catalog.Entry e:catalog.mods)if("Mod_Juggernaut".equals(e.id)){
   Path f=Files.createTempFile("catalog",".h3mod");
   try{
    Catalog.download(e.url,f.toFile());
    ModPackage m=new ModPackage(f.toFile());
    if(!m.id.equals(e.id)||m.version!=e.version||Files.size(f)!=e.size)throw new AssertionError();
    System.out.println("PASS catalog and download "+m.name+" "+e.size);
    return;
   }finally{Files.deleteIfExists(f);}
  }
  throw new AssertionError("Juggernaut missing");
 }
}
