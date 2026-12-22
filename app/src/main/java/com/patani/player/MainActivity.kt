package com.patani.player
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.*
class MainActivity:Activity(){
 var fileCb:ValueCallback<Array<Uri>>?=null
 lateinit var web:WebView
 companion object{var instance:MainActivity?=null}
 fun js(code:String){runOnUiThread{web.evaluateJavascript(code,null)}}
 inner class Bridge{
  @JavascriptInterface fun songsJson():String=getSharedPreferences("p",MODE_PRIVATE).getString("songs","[]")?:"[]"
  @JavascriptInterface fun nowPlaying(title:String,playing:Boolean,pos:Long,dur:Long){
   getSharedPreferences("p",MODE_PRIVATE).edit().putString("title",title).putBoolean("playing",playing).putLong("pos",pos).putLong("dur",dur).apply()
   PataniWidget.refresh(this@MainActivity)
   val i=Intent(this@MainActivity,PlayerService::class.java).apply{action="UPDATE";putExtra("title",title);putExtra("playing",playing);putExtra("pos",pos);putExtra("dur",dur)}
   try{startForegroundService(i)}catch(e:Exception){try{startService(i)}catch(e2:Exception){}}}}
 override fun onCreate(b:Bundle?){super.onCreate(b);instance=this
  try{requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"),5)}catch(e:Exception){}
  try{val pm=getSystemService(android.os.PowerManager::class.java);if(!pm.isIgnoringBatteryOptimizations(packageName))startActivity(Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,Uri.parse("package:"+packageName)))}catch(e:Exception){}
  web=WebView(this)
  web.settings.javaScriptEnabled=true
  web.settings.domStorageEnabled=true
  web.settings.mediaPlaybackRequiresUserGesture=false
  web.settings.allowFileAccess=true
  web.addJavascriptInterface(Bridge(),"Android")
  web.webChromeClient=object:WebChromeClient(){
   override fun onShowFileChooser(w:WebView?,cb:ValueCallback<Array<Uri>>?,params:FileChooserParams?):Boolean{
    fileCb?.onReceiveValue(null);fileCb=cb
    val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="audio/*";addCategory(Intent.CATEGORY_OPENABLE);putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true)}
    startActivityForResult(i,42);return true}}
  web.webViewClient=object:WebViewClient(){
   override fun shouldInterceptRequest(w:WebView?,req:WebResourceRequest?):WebResourceResponse?{
    val u=req?.url?.toString()?:""
    if(u.startsWith("https://patani.local/song/")){
     try{val name=Uri.decode(u.removePrefix("https://patani.local/song/"))
      val f=java.io.File(java.io.File(filesDir,"songs"),name)
      if(f.exists())return WebResourceResponse("audio/mpeg","UTF-8",f.inputStream())
     }catch(e:Exception){}}
    return null}}
  setContentView(web)
  web.loadUrl("file:///android_asset/studio.html")}
 override fun onPause(){super.onPause()}
 override fun onDestroy(){if(instance==this)instance=null;super.onDestroy()} // ไม่หยุด WebView เพลงเล่นพื้นหลังต่อ
 override fun onActivityResult(r:Int,res:Int,data:Intent?){super.onActivityResult(r,res,data)
  if(r==42){val uris=mutableListOf<Uri>()
   data?.clipData?.let{c->for(i in 0 until c.itemCount)uris.add(c.getItemAt(i).uri)}
   if(uris.isEmpty())data?.data?.let{uris.add(it)}
   fileCb?.onReceiveValue(null);fileCb=null
   if(uris.isNotEmpty())Thread{
    val dir=java.io.File(filesDir,"songs");dir.mkdirs()
    val prefs=getSharedPreferences("p",MODE_PRIVATE)
    val arr=org.json.JSONArray(prefs.getString("songs","[]"))
    val known=mutableSetOf<String>();for(i in 0 until arr.length())known.add(arr.getJSONObject(i).optString("url"))
    uris.forEach{u->try{
     var name="song.mp3";contentResolver.query(u,null,null,null,null)?.use{c->if(c.moveToFirst()){val i=c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);if(i>=0)name=c.getString(i)?:"song.mp3"}}
     val out=java.io.File(dir,name.replace("/","_"))
     if(!out.exists())contentResolver.openInputStream(u)?.use{inp->out.outputStream().use{inp.copyTo(it)}}
     val url="file://"+out.absolutePath
     if(url !in known){arr.put(org.json.JSONObject().put("name",name).put("url",url));known.add(url)}
    }catch(e:Exception){}}
    prefs.edit().putString("songs",arr.toString()).apply()
    js("addNativeSongs("+arr.toString()+")")
   }.start()}}
}
