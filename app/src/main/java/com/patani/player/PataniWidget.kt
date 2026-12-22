package com.patani.player
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
class PataniWidget:AppWidgetProvider(){
 override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){ids.forEach{update(c,m,it)}}
 override fun onReceive(c:Context,i:Intent){super.onReceive(c,i)
  when(i.action){
   "com.patani.TOGGLE"->MainActivity.instance?.js("togglePlay()")?:openApp(c)
   "com.patani.NEXT"->MainActivity.instance?.js("nextSong()")?:openApp(c)
   "com.patani.PREV"->MainActivity.instance?.js("prevSong()")?:openApp(c)}}
 fun openApp(c:Context){c.startActivity(Intent(c,MainActivity::class.java).apply{addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)})}
 companion object{
  fun refresh(c:Context){val m=AppWidgetManager.getInstance(c)
   m.getAppWidgetIds(ComponentName(c,PataniWidget::class.java)).forEach{update(c,m,it)}}
  fun pi(c:Context,a:String,code:Int)=PendingIntent.getBroadcast(c,code,Intent(a).setPackage(c.packageName),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  fun update(c:Context,m:AppWidgetManager,id:Int){
   val v=RemoteViews(c.packageName,R.layout.widget_patani)
   val prefs=c.getSharedPreferences("p",Context.MODE_PRIVATE)
   v.setTextViewText(R.id.wtitle,prefs.getString("title","PATANI PLAYER"))
   v.setTextViewText(R.id.wplay,if(prefs.getBoolean("playing",false))"⏸" else "▶")
   v.setOnClickPendingIntent(R.id.wplay,pi(c,"com.patani.TOGGLE",11))
   v.setOnClickPendingIntent(R.id.wnext,pi(c,"com.patani.NEXT",12))
   v.setOnClickPendingIntent(R.id.wprev,pi(c,"com.patani.PREV",13))
   v.setOnClickPendingIntent(R.id.wtitle,PendingIntent.getActivity(c,14,Intent(c,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
   m.updateAppWidget(id,v)}}}
