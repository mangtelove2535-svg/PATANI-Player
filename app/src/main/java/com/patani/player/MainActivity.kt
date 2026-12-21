
package com.patani.player
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.media.audiofx.*
import android.net.Uri
import android.os.*
import android.provider.OpenableColumns
import android.view.Gravity
import android.webkit.*
import android.widget.*
import java.net.URLEncoder
import android.graphics.*
import android.media.MediaMetadataRetriever
import android.provider.MediaStore
import android.content.ContentUris
class SpecView(c:android.content.Context):android.view.View(c){
 val bars=FloatArray(24); val paint=Paint()
 override fun onDraw(cv:Canvas){super.onDraw(cv);cv.drawColor(Color.BLACK)
  val w=width/24f
  for(i in 0 until 24){val h=(bars[i].coerceIn(0f,1f))*(height-10)
   paint.color=when{bars[i]>0.8f->Color.RED;bars[i]>0.55f->Color.YELLOW;else->Color.parseColor("#00FF66")}
   cv.drawRect(i*w+2,height-h,(i+1)*w-2,height.toFloat(),paint)}}}

class MainActivity:Activity(){
 var mp:MediaPlayer?=null; var eq:Equalizer?=null; var bass:BassBoost?=null; var virt:Virtualizer?=null; var loud:LoudnessEnhancer?=null; var reverb:PresetReverb?=null
 val songs=mutableListOf<Uri>(); val names=mutableListOf<String>(); var idx=0
 lateinit var lcd:TextView; lateinit var list:ListView; lateinit var seek:SeekBar; lateinit var web:WebView
 lateinit var panelMp3:LinearLayout; lateinit var panelYt:LinearLayout; lateinit var panelEq:LinearLayout
 val sliders=mutableListOf<SeekBar>(); var specView:SpecView?=null; var visualizer:Visualizer?=null; var art:ImageView?=null; var balance=0f; var vol=0.8f; val favs=mutableSetOf<Int>(); val handler=Handler(Looper.getMainLooper())
 var green=Color.parseColor("#00FF66"); var gold=Color.parseColor("#FFCC00")
 fun tv(t:String,c:Int=Color.WHITE,s:Float=14f)=TextView(this).apply{text=t;setTextColor(c);textSize=s;typeface=Typeface.MONOSPACE}
 fun metal(c1:String,c2:String,stroke:Int)=GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,intArrayOf(Color.parseColor(c1),Color.parseColor(c2))).apply{cornerRadius=14f;setStroke(3,stroke)}
 fun btn(t:String,fn:()->Unit)=Button(this).apply{text=t;setTextColor(green);background=metal("#5A5A66","#23232B",Color.parseColor("#8A8A96"));typeface=Typeface.MONOSPACE;setShadowLayer(4f,0f,2f,Color.BLACK);setOnClickListener{fn()}}
 override fun onCreate(b:Bundle?){super.onCreate(b)
  try{green=Color.parseColor(getSharedPreferences("eq",MODE_PRIVATE).getString("themeAccent","#00FF66"));gold=Color.parseColor(getSharedPreferences("eq",MODE_PRIVATE).getString("themeGold","#FFCC00"))}catch(e:Exception){}
  try{requestPermissions(arrayOf(android.Manifest.permission.READ_MEDIA_AUDIO,android.Manifest.permission.RECORD_AUDIO),7)}catch(e:Exception){}
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;background=metal("#3C3C46","#14141A",Color.parseColor("#777784"));setPadding(24,48,24,24)}
  root.addView(tv("◉  ⚡ PATANI PLAYER ⚡  ◉",gold,26f).apply{gravity=Gravity.CENTER;setShadowLayer(6f,0f,3f,Color.BLACK)})
  root.addView(tv("MP3  •  YOUTUBE  •  EQUALIZER",green,12f).apply{gravity=Gravity.CENTER})
  lcd=tv("♪ พร้อมเล่นเพลง ♪",green,16f).apply{background=metal("#061206","#000000",Color.parseColor("#00AA44"));setPadding(20,24,20,24);gravity=Gravity.CENTER}
  root.addView(lcd)
  art=ImageView(this).apply{setBackgroundColor(Color.BLACK);scaleType=ImageView.ScaleType.CENTER_CROP}
  root.addView(art,LinearLayout.LayoutParams(-1,420))
  specView=SpecView(this);root.addView(specView,LinearLayout.LayoutParams(-1,220))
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
  val ctl2=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  ctl2.addView(btn("🔀 SHUFFLE"){if(songs.isNotEmpty())play((0 until songs.size).random())},LinearLayout.LayoutParams(0,-2,1f))
  ctl2.addView(btn("⏹ STOP"){mp?.pause();mp?.seekTo(0)},LinearLayout.LayoutParams(0,-2,1f))
  ctl2.addView(btn("🔁 REPEAT"){mp?.isLooping=!(mp?.isLooping?:false);lcd.text=if(mp?.isLooping==true)"🔁 REPEAT ON" else "REPEAT OFF"},LinearLayout.LayoutParams(0,-2,1f))
  panelMp3.addView(ctl2)
  panelMp3.addView(tv("VOLUME",gold,12f))
  panelMp3.addView(SeekBar(this).apply{max=100;progress=80;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){vol=p/100f;applyVol()};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})
  list=ListView(this);list.setBackgroundColor(Color.BLACK);list.setOnItemClickListener{_,_,p,_ ->play(p)}
  panelMp3.addView(list,LinearLayout.LayoutParams(-1,700))
  // ===== ฟีเจอร์จัดเต็ม =====
  panelMp3.addView(btn("🔍 สแกนเพลง MP3 ทั้งเครื่อง"){scanAll()})
  val rowF=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  rowF.addView(btn("⭐ ชอบเพลงนี้"){favs.add(idx);lcd.text="⭐ เพิ่มเพลงโปรดแล้ว (${favs.size} เพลง)"},LinearLayout.LayoutParams(0,-2,1f))
  rowF.addView(btn("↗ แชร์เพลง"){if(songs.isNotEmpty()){val i=Intent(Intent.ACTION_SEND).apply{type="audio/*";putExtra(Intent.EXTRA_STREAM,songs[idx]);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)};startActivity(Intent.createChooser(i,"แชร์เพลง"))}},LinearLayout.LayoutParams(0,-2,1f))
  panelMp3.addView(rowF)
  panelMp3.addView(tv("ความเร็วเพลง  0.5x — 2.0x",gold,12f))
  panelMp3.addView(SeekBar(this).apply{max=150;progress=50;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){try{mp?.playbackParams=mp!!.playbackParams.setSpeed(0.5f+p/100f)}catch(e:Exception){}};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})
  panelMp3.addView(tv("สมดุลเสียง  ซ้าย ◀ ▶ ขวา",gold,12f))
  panelMp3.addView(SeekBar(this).apply{max=100;progress=50;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){balance=(p-50)/50f;applyVol()};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})
  panelMp3.addView(tv("⏰ ตั้งเวลาปิดเพลง",gold,12f))
  val rowS=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  listOf(15,30,60).forEach{m->rowS.addView(btn("$m นาที"){lcd.text="⏰ จะหยุดเพลงใน $m นาที";handler.postDelayed({mp?.pause();lcd.text="⏰ หยุดตามเวลาที่ตั้งไว้"},m*60000L)},LinearLayout.LayoutParams(0,-2,1f))}
  panelMp3.addView(rowS)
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
 fun prefs()=getSharedPreferences("eq",MODE_PRIVATE)
 fun saveEq(){val e=prefs().edit();sliders.forEachIndexed{i,sb->e.putInt("band$i",sb.progress-1500)};e.apply()}
 fun buildEq(){
  panelEq.removeAllViews();sliders.clear()
  try{eq?.release()}catch(e:Exception){}
  val session=mp?.audioSessionId?:0
  try{eq=Equalizer(0,session).apply{enabled=true}}catch(e:Exception){}
  try{bass=BassBoost(0,session).apply{enabled=true}}catch(e:Exception){}
  try{virt=Virtualizer(0,session).apply{enabled=true}}catch(e:Exception){}
  try{loud=LoudnessEnhancer(session).apply{enabled=true;setTargetGain(prefs().getInt("loud",200))}}catch(e:Exception){}
  try{reverb=PresetReverb(0,session).apply{enabled=true;preset=prefs().getInt("reverb",0).toShort()}}catch(e:Exception){}
  try{bass?.setStrength(prefs().getInt("bass",500).toShort())}catch(e:Exception){}
  try{virt?.setStrength(prefs().getInt("virt",500).toShort())}catch(e:Exception){}
  panelEq.addView(tv("EQUALIZER  (ใช้กับเพลง MP3 ในแอป)",gold,16f))
  val presets=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  listOf("FLAT" to listOf(0,0,0,0,0),"ROCK" to listOf(700,300,-200,400,800),"POP" to listOf(300,600,800,600,300),"BASS" to listOf(1300,900,200,0,200),"VOCAL" to listOf(-300,0,900,1100,500)).forEach{(n,vals)->
   presets.addView(btn(n){vals.forEachIndexed{i,v->try{eq?.setBandLevel(i.toShort(),v.toShort())}catch(e:Exception){};if(i<sliders.size)sliders[i].progress=v+1500};saveEq()},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(presets)
  val bands=eq?.numberOfBands?.toInt()?:5
  for(i in 0 until bands){
   val f=(eq?.getCenterFreq(i.toShort())?:0)/1000
   val saved=prefs().getInt("band$i",0)
   try{eq?.setBandLevel(i.toShort(),saved.toShort())}catch(e:Exception){}
   val label=tv("",green)
   fun upd(v:Int){label.text=(if(f>=1000)"${f/1000} kHz" else "$f Hz")+"    "+(if(v>=0)"+" else "")+"%.1f dB".format(v/100f)}
   upd(saved);panelEq.addView(label)
   lateinit var sb:SeekBar
   sb=SeekBar(this).apply{max=3000;progress=saved+1500;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
    override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){try{eq?.setBandLevel(i.toShort(),(p-1500).toShort())}catch(e:Exception){};upd(p-1500);if(u)saveEq()}
    override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){saveEq()}})}
   sliders.add(sb)
   val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
   row.addView(btn("−"){sb.progress=(sb.progress-50).coerceAtLeast(0);saveEq()})
   row.addView(sb,LinearLayout.LayoutParams(0,-2,1f))
   row.addView(btn("+"){sb.progress=(sb.progress+50).coerceAtMost(3000);saveEq()})
   panelEq.addView(row)}
  fun extra(name:String,key:String,def:Int,fn:(Int)->Unit){panelEq.addView(tv(name,gold));panelEq.addView(SeekBar(this).apply{max=1000;progress=prefs().getInt(key,def);setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){fn(p);if(u)prefs().edit().putInt(key,p).apply()};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})}
  extra("BASS BOOST","bass",500){try{bass?.setStrength(it.toShort())}catch(e:Exception){}}
  extra("SURROUND","virt",500){try{virt?.setStrength(it.toShort())}catch(e:Exception){}}
  extra("PREAMP / LOUDNESS","loud",500){try{loud?.setTargetGain(it-300);prefs().edit().putInt("loud",it-300).apply()}catch(e:Exception){}}
  panelEq.addView(tv("REVERB เสียงก้อง",gold))
  val rowR=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  listOf("ปิด" to 0,"ห้องเล็ก" to 1,"ห้องใหญ่" to 2,"ฮอลล์" to 3,"โบสถ์" to 5,"ถ้ำ" to 6).forEach{(n,v)->rowR.addView(btn(n){try{reverb?.preset=v.toShort()}catch(e:Exception){};prefs().edit().putInt("reverb",v).apply()},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(rowR)
  panelEq.addView(tv("🎨 ธีม / THEME",gold,16f))
  val themes=listOf("Winamp เขียว" to ("#00FF66" to "#FFCC00"),"ทอง Hi-Fi" to ("#FFCC00" to "#FFF2B0"),"นีออนม่วง" to ("#CC66FF" to "#FF66CC"),"แดงไฟ" to ("#FF3333" to "#FF9900"),"น้ำแข็ง" to ("#33CCFF" to "#FFFFFF"),"ชมพู" to ("#FF66AA" to "#FFCCDD"))
  var rowT=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  themes.forEachIndexed{i,(n,c)->if(i==3){panelEq.addView(rowT);rowT=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}};rowT.addView(btn(n){prefs().edit().putString("themeAccent",c.first).putString("themeGold",c.second).apply();recreate()},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(rowT)
  panelEq.addView(btn("📥 โหลดธีมจากไฟล์ (.json)"){val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="*/*";addCategory(Intent.CATEGORY_OPENABLE)};startActivityForResult(i,9)})
  panelEq.addView(tv("หมายเหตุ: EQ ปรับเพลง MP3 ในแอปได้ละเอียด ส่วนเสียง YouTube Android ไม่ยอมให้แอปอื่นแตะ EQ โดยตรง",Color.GRAY,12f))
 }
 fun nameOf(u:Uri):String{var n="เพลง";contentResolver.query(u,null,null,null,null)?.use{c->if(c.moveToFirst()){val i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)n=c.getString(i)}};return n}
 override fun onActivityResult(r:Int,res:Int,data:Intent?){super.onActivityResult(r,res,data);if(r==9&&data?.data!=null){try{val txt=contentResolver.openInputStream(data.data!!)!!.bufferedReader().readText();val a=Regex("#[0-9A-Fa-f]{6}").findAll(txt).map{it.value}.toList();if(a.isNotEmpty())prefs().edit().putString("themeAccent",a[0]).putString("themeGold",a.getOrElse(1){"#FFCC00"}).apply();recreate()}catch(e:Exception){};return}
  if(r==1&&data!=null){
  val clip=data.clipData
  if(clip!=null)for(i in 0 until clip.itemCount){val u=clip.getItemAt(i).uri;try{contentResolver.takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(e:Exception){};songs.add(u);names.add(nameOf(u))}
  else data.data?.let{u->try{contentResolver.takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(e:Exception){};songs.add(u);names.add(nameOf(u))}
  list.adapter=ArrayAdapter(this,android.R.layout.simple_list_item_1,names)
  lcd.text="♪ เพิ่มแล้ว ${songs.size} เพลง กดชื่อเพลงเพื่อเล่น"}}
 fun applyVol(){val l=vol*(1f-maxOf(0f,balance));val r=vol*(1f+minOf(0f,balance));try{mp?.setVolume(l,r)}catch(e:Exception){}}
 fun scanAll(){try{
   val cur=contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,arrayOf(MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST),MediaStore.Audio.Media.IS_MUSIC+"!=0",null,MediaStore.Audio.Media.TITLE+" ASC")
   var n=0;cur?.use{c->while(c.moveToNext()){val id=c.getLong(0);songs.add(ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id));names.add((c.getString(2)?:"")+" - "+(c.getString(1)?:"เพลง"));n++}}
   list.adapter=object:ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,names.mapIndexed{i,nm->"${i+1}. $nm"}){override fun getView(pos:Int,v:android.view.View?,par:android.view.ViewGroup):android.view.View{val t=super.getView(pos,v,par) as TextView;t.setTextColor(green);t.typeface=Typeface.MONOSPACE;t.setBackgroundColor(Color.BLACK);return t}}
   lcd.text="🔍 เจอเพลงในเครื่อง $n เพลง"}catch(e:Exception){lcd.text="สแกนไม่ได้ ต้องอนุญาตสิทธิ์ก่อน"}}
 fun showMeta(u:Uri){try{val r=MediaMetadataRetriever();r.setDataSource(this,u)
   val title=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);val artist=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);val album=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
   if(title!=null)lcd.text="▶ $artist - $title\n💿 $album"
   val pic=r.embeddedPicture;if(pic!=null)art?.setImageBitmap(BitmapFactory.decodeByteArray(pic,0,pic.size)) else art?.setImageDrawable(null)
   r.release()}catch(e:Exception){}}
 fun attachVisualizer(){try{visualizer?.release();visualizer=Visualizer(mp!!.audioSessionId).apply{
   captureSize=Visualizer.getCaptureSizeRange()[1]
   setDataCaptureListener(object:Visualizer.OnDataCaptureListener{
    override fun onWaveFormDataCapture(v:Visualizer?,w:ByteArray?,r:Int){}
    override fun onFftDataCapture(v:Visualizer?,fft:ByteArray?,r:Int){if(fft==null)return
     for(i in 0 until 24){val re=fft.getOrElse(i*2+2){0}.toFloat();val im=fft.getOrElse(i*2+3){0}.toFloat();specView?.bars?.set(i,(kotlin.math.sqrt(re*re+im*im)/90f).coerceIn(0.03f,1f))}
     specView?.postInvalidate()}},Visualizer.getMaxCaptureRate()/2,false,true)
   enabled=true}}catch(e:Exception){}}
 fun play(i:Int){if(songs.isEmpty())return;idx=(i+songs.size)%songs.size
  try{mp?.release();mp=MediaPlayer().apply{setDataSource(this@MainActivity,songs[idx]);prepare();start();setOnCompletionListener{play(idx+1)}}
  lcd.text="▶ "+names[idx];buildEq();showMeta(songs[idx]);attachVisualizer();applyVol()}catch(e:Exception){lcd.text="เล่นไม่ได้: ${e.message}"}}
 override fun onDestroy(){mp?.release();super.onDestroy()}
}
