
package com.patani.player
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.MediaPlayer
import android.media.audiofx.*
import android.net.Uri
import android.os.*
import android.provider.OpenableColumns
import android.view.Gravity
import android.webkit.*
import android.widget.*
import java.net.URLEncoder
class MainActivity:Activity(){
 var mp:MediaPlayer?=null; var eq:Equalizer?=null; var bass:BassBoost?=null; var virt:Virtualizer?=null; var loud:LoudnessEnhancer?=null
 val songs=mutableListOf<Uri>(); val names=mutableListOf<String>(); var idx=0
 lateinit var lcd:TextView; lateinit var list:ListView; lateinit var seek:SeekBar; lateinit var web:WebView
 lateinit var panelMp3:LinearLayout; lateinit var panelYt:LinearLayout; lateinit var panelEq:LinearLayout
 val sliders=mutableListOf<SeekBar>(); val handler=Handler(Looper.getMainLooper())
 var green=Color.parseColor("#00FF66"); var gold=Color.parseColor("#FFCC00")
 fun tv(t:String,c:Int=Color.WHITE,s:Float=14f)=TextView(this).apply{text=t;setTextColor(c);textSize=s;typeface=Typeface.MONOSPACE}
 fun btn(t:String,fn:()->Unit)=Button(this).apply{text=t;setTextColor(green);setBackgroundColor(Color.parseColor("#3A3A3A"));typeface=Typeface.MONOSPACE;setOnClickListener{fn()}}
 override fun onCreate(b:Bundle?){super.onCreate(b)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.parseColor("#1E1E24"));setPadding(24,36,24,24)}
  root.addView(tv("PATANI PLAYER",gold,26f).apply{gravity=Gravity.CENTER})
  root.addView(tv("MP3  •  YOUTUBE  •  EQUALIZER",green,12f).apply{gravity=Gravity.CENTER})
  lcd=tv("♪ พร้อมเล่นเพลง ♪",green,16f).apply{setBackgroundColor(Color.BLACK);setPadding(20,24,20,24);gravity=Gravity.CENTER}
  root.addView(lcd)
  val tabs=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  panelMp3=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  panelYt=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;visibility=android.view.View.GONE}
  panelEq=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;visibility=android.view.View.GONE}
  fun show(p:LinearLayout){panelMp3.visibility=android.view.View.GONE;panelYt.visibility=android.view.View.GONE;panelEq.visibility=android.view.View.GONE;p.visibility=android.view.View.VISIBLE}
  tabs.addView(btn("MP3"){show(panelMp3)},LinearLayout.LayoutParams(0,-2,1f))
  tabs.addView(btn("YOUTUBE"){show(panelYt)},LinearLayout.LayoutParams(0,-2,1f))
  tabs.addView(btn("EQ"){show(panelEq)},LinearLayout.LayoutParams(0,-2,1f))
  root.addView(tabs)
  // MP3
  panelMp3.addView(btn("＋ เพิ่มเพลง MP3 จากเครื่อง"){val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="audio/*";putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);addCategory(Intent.CATEGORY_OPENABLE)};startActivityForResult(i,1)})
  seek=SeekBar(this);seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){if(u)mp?.seekTo(p)};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})
  panelMp3.addView(seek)
  val ctl=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  ctl.addView(btn("⏮"){play(idx-1)},LinearLayout.LayoutParams(0,-2,1f))
  ctl.addView(btn("▶"){if(mp==null&&songs.isNotEmpty())play(idx) else mp?.start()},LinearLayout.LayoutParams(0,-2,1f))
  ctl.addView(btn("⏸"){mp?.pause()},LinearLayout.LayoutParams(0,-2,1f))
  ctl.addView(btn("⏭"){play(idx+1)},LinearLayout.LayoutParams(0,-2,1f))
  panelMp3.addView(ctl)
  list=ListView(this);list.setBackgroundColor(Color.BLACK);list.setOnItemClickListener{_,_,p,_ ->play(p)}
  panelMp3.addView(list,LinearLayout.LayoutParams(-1,700))
  // YouTube
  val q=EditText(this).apply{hint="ค้นหาเพลง หรือวางลิงก์ YouTube";setTextColor(Color.WHITE);setHintTextColor(Color.GRAY)}
  panelYt.addView(q)
  panelYt.addView(btn("ค้นหา / เล่น YouTube"){
   val t=q.text.toString().trim()
   val id=Regex("(?:v=|youtu.be/|shorts/)([A-Za-z0-9_-]{11})").find(t)?.groupValues?.get(1)
   if(id!=null)web.loadUrl("https://www.youtube.com/embed/$id?autoplay=1&playsinline=1")
   else web.loadUrl("https://m.youtube.com/results?search_query="+URLEncoder.encode(t,"UTF-8"))
   lcd.text="▶ YouTube: $t"})
  web=WebView(this);web.settings.javaScriptEnabled=true;web.settings.mediaPlaybackRequiresUserGesture=false;web.settings.domStorageEnabled=true;web.webViewClient=WebViewClient();web.webChromeClient=WebChromeClient()
  web.loadUrl("https://m.youtube.com")
  panelYt.addView(web,LinearLayout.LayoutParams(-1,1100))
  // EQ built after player session known; build with session 0 initially, reattach on play
  buildEq()
  root.addView(panelMp3);root.addView(panelYt);root.addView(panelEq)
  setContentView(ScrollView(this).apply{addView(root);setBackgroundColor(Color.parseColor("#1E1E24"))})
  handler.post(object:Runnable{override fun run(){try{mp?.let{seek.max=it.duration;seek.progress=it.currentPosition}}catch(e:Exception){};handler.postDelayed(this,500)}})
 }
 fun buildEq(){
  panelEq.removeAllViews();sliders.clear()
  try{eq?.release()}catch(e:Exception){}
  val session=mp?.audioSessionId?:0
  try{eq=Equalizer(0,session).apply{enabled=true}}catch(e:Exception){}
  try{bass=BassBoost(0,session).apply{enabled=true}}catch(e:Exception){}
  try{virt=Virtualizer(0,session).apply{enabled=true}}catch(e:Exception){}
  try{loud=LoudnessEnhancer(session).apply{enabled=true}}catch(e:Exception){}
  panelEq.addView(tv("EQUALIZER  (ใช้กับเพลง MP3 ในแอป)",gold,16f))
  val presets=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  listOf("FLAT" to listOf(0,0,0,0,0),"ROCK" to listOf(700,300,-200,400,800),"POP" to listOf(300,600,800,600,300),"BASS" to listOf(1300,900,200,0,200),"VOCAL" to listOf(-300,0,900,1100,500)).forEach{(n,vals)->
   presets.addView(btn(n){vals.forEachIndexed{i,v->try{eq?.setBandLevel(i.toShort(),v.toShort())}catch(e:Exception){};if(i<sliders.size)sliders[i].progress=v+1500}},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(presets)
  val bands=eq?.numberOfBands?.toInt()?:5
  for(i in 0 until bands){
   val f=(eq?.getCenterFreq(i.toShort())?:0)/1000
   panelEq.addView(tv(if(f>=1000)"${f/1000} kHz" else "$f Hz",green))
   val sb=SeekBar(this).apply{max=3000;progress=1500;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
    override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){try{eq?.setBandLevel(i.toShort(),(p-1500).toShort())}catch(e:Exception){}}
    override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})}
   sliders.add(sb);panelEq.addView(sb)}
  fun extra(name:String,fn:(Int)->Unit){panelEq.addView(tv(name,gold));panelEq.addView(SeekBar(this).apply{max=1000;progress=500;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){fn(p)};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})}
  extra("BASS BOOST"){try{bass?.setStrength(it.toShort())}catch(e:Exception){}}
  extra("SURROUND"){try{virt?.setStrength(it.toShort())}catch(e:Exception){}}
  extra("PREAMP / LOUDNESS"){try{loud?.setTargetGain(it-300)}catch(e:Exception){}}
  panelEq.addView(tv("🎨 ธีม / THEME",gold,16f))
  val themes=listOf("Winamp เขียว" to ("#00FF66" to "#FFCC00"),"ทอง Hi-Fi" to ("#FFCC00" to "#FFF2B0"),"นีออนม่วง" to ("#CC66FF" to "#FF66CC"),"แดงไฟ" to ("#FF3333" to "#FF9900"),"น้ำแข็ง" to ("#33CCFF" to "#FFFFFF"),"ชมพู" to ("#FF66AA" to "#FFCCDD"))
  var rowT=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  themes.forEachIndexed{i,(n,c)->if(i==3){panelEq.addView(rowT);rowT=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}}
   rowT.addView(btn(n){prefs().edit().putString("themeAccent",c.first).putString("themeGold",c.second).apply();recreate()},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(rowT)
  panelEq.addView(btn("📥 โหลดธีมจากไฟล์ (.json)"){val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="*/*";addCategory(Intent.CATEGORY_OPENABLE)};startActivityForResult(i,9)})
  panelEq.addView(tv("ไฟล์ธีมตัวอย่าง: {\"accent\":\"#00FF66\",\"gold\":\"#FFCC00\"}",Color.GRAY,11f))
  panelEq.addView(tv("หมายเหตุ: EQ ปรับเพลง MP3 ในแอปได้ละเอียด ส่วนเสียง YouTube Android ไม่ยอมให้แอปอื่นแตะ EQ โดยตรง",Color.GRAY,12f))
 }
 fun nameOf(u:Uri):String{var n="เพลง";contentResolver.query(u,null,null,null,null)?.use{c->if(c.moveToFirst()){val i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)n=c.getString(i)}};return n}
 override fun onActivityResult(r:Int,res:Int,data:Intent?){super.onActivityResult(r,res,data);if(r==1&&data!=null){
  val clip=data.clipData
  if(clip!=null)for(i in 0 until clip.itemCount){val u=clip.getItemAt(i).uri;try{contentResolver.takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(e:Exception){};songs.add(u);names.add(nameOf(u))}
  else data.data?.let{u->try{contentResolver.takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(e:Exception){};songs.add(u);names.add(nameOf(u))}
  list.adapter=ArrayAdapter(this,android.R.layout.simple_list_item_1,names)
  lcd.text="♪ เพิ่มแล้ว ${songs.size} เพลง กดชื่อเพลงเพื่อเล่น"}}
 fun play(i:Int){if(songs.isEmpty())return;idx=(i+songs.size)%songs.size
  try{mp?.release();mp=MediaPlayer().apply{setDataSource(this@MainActivity,songs[idx]);prepare();start();setOnCompletionListener{play(idx+1)}}
  lcd.text="▶ "+names[idx];buildEq()}catch(e:Exception){lcd.text="เล่นไม่ได้: ${e.message}"}}
 override fun onDestroy(){mp?.release();super.onDestroy()}
}
