package com.patani.player
import android.app.*
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.IBinder
import android.os.PowerManager
class PlayerService:Service(){
 var session:MediaSession?=null
 var wake:PowerManager.WakeLock?=null
 override fun onBind(i:Intent?):IBinder?=null
 override fun onCreate(){super.onCreate()
  val nm=getSystemService(NotificationManager::class.java)
  nm.createNotificationChannel(NotificationChannel("play","PATANI PLAYER",NotificationManager.IMPORTANCE_LOW))
  wake=(getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"patani:play")
  session=MediaSession(this,"PATANI").apply{
   setCallback(object:MediaSession.Callback(){
    override fun onPlay(){MainActivity.instance?.js("togglePlay()")}
    override fun onPause(){MainActivity.instance?.js("togglePlay()")}
    override fun onSkipToNext(){MainActivity.instance?.js("nextSong()")}
    override fun onSkipToPrevious(){MainActivity.instance?.js("prevSong()")}})
   isActive=true}}
 fun act(a:String,code:Int):PendingIntent{
  val i=Intent(this,PlayerService::class.java).apply{action=a}
  return PendingIntent.getService(this,code,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)}
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  when(intent?.action){
   "TOGGLE"->MainActivity.instance?.js("togglePlay()")
   "NEXT"->MainActivity.instance?.js("nextSong()")
   "PREV"->MainActivity.instance?.js("prevSong()")}
  val prefs=getSharedPreferences("p",MODE_PRIVATE)
  val title=intent?.getStringExtra("title")?:prefs.getString("title","PATANI PLAYER")?:"PATANI PLAYER"
  val playing=intent?.getBooleanExtra("playing",prefs.getBoolean("playing",false))?:false
  val pos=intent?.getLongExtra("pos",prefs.getLong("pos",0))?:0
  val dur=intent?.getLongExtra("dur",prefs.getLong("dur",0))?:0
  session?.setMetadata(MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,title).putString(MediaMetadata.METADATA_KEY_ARTIST,"PATANI PLAYER").putLong(MediaMetadata.METADATA_KEY_DURATION,dur).build())
  session?.setPlaybackState(PlaybackState.Builder()
   .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS)
   .setState(if(playing)PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,pos,if(playing)1f else 0f).build())
  if(playing){if(wake?.isHeld!=true)wake?.acquire(4*60*60*1000L)}else if(wake?.isHeld==true)wake?.release()
  val open=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val n=Notification.Builder(this,"play")
   .setSmallIcon(android.R.drawable.ic_media_play)
   .setContentTitle(title).setContentText("PATANI PLAYER")
   .setContentIntent(open).setOngoing(playing).setVisibility(Notification.VISIBILITY_PUBLIC)
   .addAction(android.R.drawable.ic_media_previous,"ก่อนหน้า",act("PREV",1))
   .addAction(if(playing)android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,if(playing)"หยุด" else "เล่น",act("TOGGLE",2))
   .addAction(android.R.drawable.ic_media_next,"ถัดไป",act("NEXT",3))
   .setStyle(Notification.MediaStyle().setMediaSession(session?.sessionToken).setShowActionsInCompactView(0,1,2))
   .build()
  try{startForeground(7,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)}catch(e:Exception){startForeground(7,n)}
  return START_STICKY}
 override fun onDestroy(){if(wake?.isHeld==true)wake?.release();session?.release();super.onDestroy()}
}
