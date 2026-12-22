package com.patani.player
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.*
class MainActivity:Activity(){
 var fileCb:ValueCallback<Array<Uri>>?=null
 override fun onCreate(b:Bundle?){super.onCreate(b)
  val web=WebView(this)
  web.settings.javaScriptEnabled=true
  web.settings.domStorageEnabled=true
  web.settings.mediaPlaybackRequiresUserGesture=false
  web.settings.allowFileAccess=true
  web.webChromeClient=object:WebChromeClient(){
   override fun onShowFileChooser(w:WebView?,cb:ValueCallback<Array<Uri>>?,params:FileChooserParams?):Boolean{
    fileCb?.onReceiveValue(null);fileCb=cb
    val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="audio/*";addCategory(Intent.CATEGORY_OPENABLE);putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true)}
    startActivityForResult(i,42);return true}}
  web.webViewClient=WebViewClient()
  setContentView(web)
  web.loadUrl("file:///android_asset/studio.html")}
 override fun onActivityResult(r:Int,res:Int,data:Intent?){super.onActivityResult(r,res,data)
  if(r==42){val uris=mutableListOf<Uri>()
   data?.clipData?.let{c->for(i in 0 until c.itemCount)uris.add(c.getItemAt(i).uri)}
   if(uris.isEmpty())data?.data?.let{uris.add(it)}
   uris.forEach{try{contentResolver.takePersistableUriPermission(it,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(e:Exception){}}
   fileCb?.onReceiveValue(if(uris.isEmpty())null else uris.toTypedArray());fileCb=null}}
}
