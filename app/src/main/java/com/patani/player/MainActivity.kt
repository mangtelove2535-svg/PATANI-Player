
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

var THEME=0
fun C(hex:String):Int{
 val bg=arrayOf("#06121E","#0A0703","#0B0618","#FFF8EF","#07140E")
 val bg2=arrayOf("#02070A","#000000","#050210","#F3E9D8","#020A05")
 val panel=arrayOf("#10222E","#1C1408","#1B1033","#FFFFFF","#10241A")
 val accent=arrayOf("#FF8A1E","#E8B84B","#B45CFF","#FF7A1A","#FF8A1E")
 val mint=arrayOf("#2DD4BF","#FFD98A","#22D3EE","#14B8A6","#3DDCB4")
 val stroke=arrayOf("#2A4A5A","#8A6A2A","#6D28D9","#E8D9C4","#2A5A3A")
 val h=hex.uppercase()
 val out=when(h){
  "#05080A","#02070A","#000000","#061206","#14141A"->bg2[THEME]
  "#10161C","#0B1A1E","#161E26","#0A1218","#111920","#23232B","#1E1E24","#2A0E0E","#0E2A18","#3A0E12","#123324"->panel[THEME]
  "#3C3C46","#5A5A66"->bg[THEME]
  "#33404D","#2A3642","#394650","#5A6B7A","#777784","#8A8A96","#5A5A66"->stroke[THEME]
  "#00FF66","#4DFF88","#33FF77","#7DF9E8","#00AA44","#33CCFF"->mint[THEME]
  "#FFCC00","#FFAA33","#FF9900","#FF5544","#FF4455"->accent[THEME]
  "#FFFFFF","#C7D3DE","#9FB3C4","#A8B8C6","#8A9BA8","#FFF2B0","#FF8899"->if(THEME==3)"#1E2A33" else h
  else->h}
 return Color.parseColor(out)}

class SpecView(c:android.content.Context):android.view.View(c){
 val bars=FloatArray(24); val paint=Paint()
 override fun onDraw(cv:Canvas){super.onDraw(cv);cv.drawColor(Color.BLACK)
  val w=width/24f
  for(i in 0 until 24){val h=(bars[i].coerceIn(0f,1f))*(height-10)
   paint.color=when{bars[i]>0.8f->Color.RED;bars[i]>0.55f->Color.YELLOW;else->C("#00FF66")}
   cv.drawRect(i*w+2,height-h,(i+1)*w-2,height.toFloat(),paint)}}}

class EqConsoleView(c:android.content.Context,val onChange:()->Unit):android.view.View(c){
 val freqs=arrayOf("25","31","40","50","63","80","100","125","160","200","250","315","400","500","630","800","1k","1.25k","1.6k","2k","2.5k","3.2k","4k","5k","6.3k","8k","10k","12.5k","16k","20k")
 val valsL=IntArray(30); val valsR=IntArray(30); var link=true
 val pt=Paint(Paint.ANTI_ALIAS_FLAG)
 fun fmt(v:Int)= (if(v>=0)"+" else "")+"%.1f".format(v/100f)
 override fun onDraw(cv:Canvas){super.onDraw(cv)
  val W=width.toFloat(); val H=height.toFloat()
  pt.color=C("#05080A"); cv.drawRect(0f,0f,W,H,pt)
  // header
  pt.color=C("#0B1A1E"); cv.drawRoundRect(RectF(4f,4f,W*0.42f,64f),10f,10f,pt)
  pt.color=C("#7DF9E8"); pt.textSize=30f; pt.typeface=Typeface.DEFAULT_BOLD; cv.drawText("PATANI EQ Premium",18f,44f,pt)
  pt.color=C("#2A0E0E"); cv.drawRoundRect(RectF(W*0.43f,4f,W*0.86f,64f),10f,10f,pt)
  pt.color=C("#FF5544"); pt.textSize=24f; cv.drawText("DSP 30 BAND L/R • LINK "+(if(link)"ON" else "OFF"),W*0.45f,44f,pt)
  pt.color=C("#0E2A18"); cv.drawRoundRect(RectF(W*0.87f,4f,W-4f,64f),10f,10f,pt)
  pt.color=C("#4DFF88"); pt.textSize=24f; cv.drawText("● DSP ON",W*0.885f,44f,pt)
  // mode tabs
  val tabs=arrayOf("MIXER","EQ 30","PARAM","FX RACK","DYNAMICS","SPATIAL","PRESETS","SIGNAL","CONSOLE","CROSSOVER")
  val tw=W/tabs.size
  for(i in tabs.indices){pt.color=if(i==1)C("#3A0E12") else C("#10161C");cv.drawRoundRect(RectF(i*tw+3,74f,(i+1)*tw-3,124f),8f,8f,pt)
   pt.style=Paint.Style.STROKE;pt.strokeWidth=2f;pt.color=if(i==1)C("#FF4455") else C("#33404D");cv.drawRoundRect(RectF(i*tw+3,74f,(i+1)*tw-3,124f),8f,8f,pt);pt.style=Paint.Style.FILL
   pt.color=if(i==1)C("#FF8899") else C("#9FB3C4");pt.textSize=19f;pt.textAlign=Paint.Align.CENTER;cv.drawText(tabs[i],i*tw+tw/2,106f,pt)}
  pt.textAlign=Paint.Align.LEFT
  val modes=arrayOf("EQ 5","EQ 10","EQ 15","EQ 30","EQ 35","EQ 45","FINE TUNE","LINK L/R")
  val mw=W*0.62f/modes.size
  for(i in modes.indices){val sel=(i==3)||(i==7&&link);pt.color=if(sel)C("#123324") else C("#10161C");cv.drawRoundRect(RectF(70f+i*mw,134f,70f+(i+1)*mw-6,176f),8f,8f,pt)
   pt.color=if(sel)C("#4DFF88") else C("#8A9BA8");pt.textSize=19f;pt.textAlign=Paint.Align.CENTER;cv.drawText(modes[i],70f+i*mw+mw/2,162f,pt)}
  pt.textAlign=Paint.Align.LEFT
  drawRow(cv,190f,(H-200f)/2,valsL,"L",C("#7DF9E8"))
  drawRow(cv,190f+(H-200f)/2,(H-200f)/2,valsR,"R",C("#FFAA33"))
 }
 fun drawRow(cv:Canvas,top:Float,h:Float,vals:IntArray,ch:String,accent:Int){
  val W=width.toFloat(); val left=92f; val right=W-92f; val cw=(right-left)/30f
  // side volume panels
  for(side in 0..1){val x=if(side==0)4f else W-84f
   pt.color=C("#161E26");cv.drawRoundRect(RectF(x,top,x+80f,top+h-8f),10f,10f,pt)
   pt.color=Color.WHITE;pt.textSize=20f;pt.textAlign=Paint.Align.CENTER;cv.drawText(if(side==0)"L VOL" else "R VOL",x+40f,top+30f,pt)
   pt.color=C("#8A9BA8");pt.textSize=15f;cv.drawText(if(side==0)"LEFT" else "RIGHT",x+40f,top+52f,pt)
   for(i in 0 until 18){pt.color=when{i<3->Color.RED;i<6->Color.YELLOW;else->C("#33FF77")};cv.drawRect(x+12f,top+70f+i*((h-150f)/18f),x+24f,top+78f+i*((h-150f)/18f),pt)}
   pt.color=C("#05080A");cv.drawRect(x+42f,top+64f,x+50f,top+h-70f,pt)
   pt.color=C("#C7D3DE");cv.drawRoundRect(RectF(x+30f,top+78f,x+62f,top+98f),4f,4f,pt)
   pt.color=Color.WHITE;pt.textSize=18f;cv.drawText("+0 dB",x+40f,top+h-24f,pt)}
  pt.textAlign=Paint.Align.LEFT
  pt.color=C("#0A1218");cv.drawRoundRect(RectF(left-64f,top,left-6f,top+h-8f),8f,8f,pt)
  pt.color=accent;pt.textSize=30f;pt.textAlign=Paint.Align.CENTER;cv.drawText(ch,left-35f,top+h/2,pt)
  pt.textSize=14f;pt.color=C("#8A9BA8");cv.drawText("30 BAND",left-35f,top+h/2+26f,pt);cv.drawText("dB",left-35f,top+h/2+48f,pt)
  val trackTop=top+44f; val trackBot=top+h-52f
  for(i in 0 until 30){val cx=left+cw*i+cw/2
   pt.color=C("#111920");cv.drawRect(left+cw*i+1,trackTop-36f,left+cw*(i+1)-1,trackBot+34f,pt)
   pt.color=if(vals[i]==0)C("#5A6B7A") else accent;pt.textSize=15f;pt.textAlign=Paint.Align.CENTER;cv.drawText(fmt(vals[i]),cx,trackTop-14f,pt)
   pt.color=C("#2A3642");for(g in 0..6){val gy=trackTop+(trackBot-trackTop)*g/6f;cv.drawLine(cx-7f,gy,cx+7f,gy,pt)}
   pt.color=C("#02070A");cv.drawRect(cx-3f,trackTop,cx+3f,trackBot,pt)
   val fy=trackBot-(vals[i]+1500)/3000f*(trackBot-trackTop)
   pt.color=C("#394650");cv.drawRoundRect(RectF(cx-cw*0.38f,fy-9f,cx+cw*0.38f,fy+9f),4f,4f,pt)
   pt.color=accent;cv.drawRect(cx-cw*0.38f,fy-2f,cx+cw*0.38f,fy+2f,pt)
   pt.color=C("#A8B8C6");pt.textSize=14f;cv.drawText(freqs[i],cx,trackBot+28f,pt)}
  pt.textAlign=Paint.Align.LEFT
 }
 override fun onTouchEvent(e:android.view.MotionEvent):Boolean{
  val W=width.toFloat(); val H=height.toFloat()
  if(e.action==android.view.MotionEvent.ACTION_DOWN&&e.y in 130f..180f&&e.x>W*0.48f){link=!link;invalidate();onChange();return true}
  val left=92f; val right=W-92f; if(e.x<left||e.x>right)return true
  val col=((e.x-left)/((right-left)/30f)).toInt().coerceIn(0,29)
  val rowH=(H-200f)/2; val isR=e.y>=190f+rowH; val top=if(isR)190f+rowH else 190f
  val trackTop=top+44f; val trackBot=top+rowH-52f
  if(e.y<trackTop-40f||e.y>trackBot+40f)return true
  val v=((trackBot-e.y)/(trackBot-trackTop)*3000f-1500f).toInt().coerceIn(-1500,1500)
  if(isR){valsR[col]=v;if(link)valsL[col]=v}else{valsL[col]=v;if(link)valsR[col]=v}
  invalidate();onChange();return true
 }
}

class MainActivity:Activity(){
 var mp:MediaPlayer?=null; var eq:Equalizer?=null; var bass:BassBoost?=null; var virt:Virtualizer?=null; var loud:LoudnessEnhancer?=null; var reverb:PresetReverb?=null
 val songs=mutableListOf<Uri>(); val names=mutableListOf<String>(); var idx=0
 lateinit var lcd:TextView; lateinit var list:ListView; lateinit var seek:SeekBar; lateinit var web:WebView
 lateinit var panelMp3:LinearLayout; lateinit var panelYt:LinearLayout; lateinit var panelEq:LinearLayout
 val sliders=mutableListOf<SeekBar>(); var console:EqConsoleView?=null; var specView:SpecView?=null; var visualizer:Visualizer?=null; var art:ImageView?=null; var balance=0f; var vol=0.8f; val favs=mutableSetOf<Int>(); val handler=Handler(Looper.getMainLooper())
 var green=C("#00FF66"); var gold=C("#FFCC00")
 fun tv(t:String,c:Int=if(THEME==3)Color.parseColor("#1E2A33") else Color.WHITE,s:Float=14f)=TextView(this).apply{text=t;setTextColor(c);textSize=s;typeface=Typeface.MONOSPACE}
 fun metal(c1:String,c2:String,stroke:Int)=GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,intArrayOf(C(c1),C(c2))).apply{cornerRadius=14f;setStroke(3,stroke)}
 fun btn(t:String,fn:()->Unit)=Button(this).apply{text=t;setTextColor(green);background=metal("#5A5A66","#23232B",C("#8A8A96"));typeface=Typeface.MONOSPACE;setShadowLayer(4f,0f,2f,Color.BLACK);setOnClickListener{fn()}}
 override fun onCreate(b:Bundle?){super.onCreate(b)
  try{THEME=getSharedPreferences("eq",MODE_PRIVATE).getInt("themeIdx",0);green=C("#00FF66");gold=C("#FFCC00")}catch(e:Exception){}
  try{requestPermissions(arrayOf(android.Manifest.permission.READ_MEDIA_AUDIO,android.Manifest.permission.RECORD_AUDIO),7)}catch(e:Exception){}
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;background=metal("#3C3C46","#14141A",C("#777784"));setPadding(24,48,24,24)}
  val logoView=ImageView(this);logoView.setImageResource(resources.getIdentifier("logo","drawable",packageName));logoView.scaleType=ImageView.ScaleType.FIT_CENTER;if(THEME==3)logoView.setColorFilter(Color.parseColor("#1E2A33"));root.addView(logoView,LinearLayout.LayoutParams(-1,170))
  root.addView(tv("MP3  •  YOUTUBE  •  EQUALIZER",green,12f).apply{gravity=Gravity.CENTER})
  lcd=tv("♪ พร้อมเล่นเพลง ♪",green,16f).apply{background=metal("#061206","#000000",C("#00AA44"));setPadding(20,24,20,24);gravity=Gravity.CENTER}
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
  setContentView(ScrollView(this).apply{addView(root);setBackgroundColor(C("#1E1E24"))})
  handler.post(object:Runnable{override fun run(){try{mp?.let{seek.max=it.duration;seek.progress=it.currentPosition}}catch(e:Exception){};handler.postDelayed(this,500)}})
 }
 fun prefs()=getSharedPreferences("eq",MODE_PRIVATE)
 fun saveEq(){val e=prefs().edit();sliders.forEachIndexed{i,sb->e.putInt("band$i",sb.progress-1500)};console?.let{c->for(i in 0 until 30){e.putInt("eq30L$i",c.valsL[i]);e.putInt("eq30R$i",c.valsR[i])};e.putBoolean("eqLink",c.link)};e.apply()}
 fun applyConsole(){val c=console?:return;val bands=eq?.numberOfBands?.toInt()?:5;for(b in 0 until bands){val from=b*30/bands;val to=(b+1)*30/bands;var sum=0;for(i in from until to)sum+=(c.valsL[i]+c.valsR[i])/2;try{eq?.setBandLevel(b.toShort(),(sum/(to-from)).toShort())}catch(e:Exception){}};saveEq()}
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
   presets.addView(btn(n){console?.let{c->for(i in 0 until 30){val pos=i/29f*(vals.size-1);val lo=pos.toInt().coerceAtMost(vals.size-2);val fr=pos-lo;val v=(vals[lo]*(1-fr)+vals[lo+1]*fr).toInt();c.valsL[i]=v;c.valsR[i]=v};c.invalidate()};applyConsole()},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(presets)
  panelEq.setBackgroundColor(C("#05080A"))
  console=EqConsoleView(this){applyConsole()}
  console!!.link=prefs().getBoolean("eqLink",true)
  for(i in 0 until 30){console!!.valsL[i]=prefs().getInt("eq30L$i",prefs().getInt("band${i/6}",0));console!!.valsR[i]=prefs().getInt("eq30R$i",console!!.valsL[i])}
  val hsv=HorizontalScrollView(this);hsv.addView(console,LinearLayout.LayoutParams(1500,1050));panelEq.addView(hsv,LinearLayout.LayoutParams(-1,1050))
  panelEq.addView(tv("ลากเฟดเดอร์ขึ้นลงเพื่อปรับ • แตะ LINK L/R เพื่อแยกซ้ายขวา • เลื่อนซ้ายขวาเพื่อดูครบ 30 แบนด์",C("#7DF9E8"),12f))
  applyConsole()
  fun extra(name:String,key:String,def:Int,fn:(Int)->Unit){panelEq.addView(tv(name,gold));panelEq.addView(SeekBar(this).apply{max=1000;progress=prefs().getInt(key,def);setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){fn(p);if(u)prefs().edit().putInt(key,p).apply()};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})}
  extra("BASS BOOST","bass",500){try{bass?.setStrength(it.toShort())}catch(e:Exception){}}
  extra("SURROUND","virt",500){try{virt?.setStrength(it.toShort())}catch(e:Exception){}}
  extra("PREAMP / LOUDNESS","loud",500){try{loud?.setTargetGain(it-300);prefs().edit().putInt("loud",it-300).apply()}catch(e:Exception){}}
  panelEq.addView(tv("REVERB เสียงก้อง",gold))
  val rowR=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  listOf("ปิด" to 0,"ห้องเล็ก" to 1,"ห้องใหญ่" to 2,"ฮอลล์" to 3,"โบสถ์" to 5,"ถ้ำ" to 6).forEach{(n,v)->rowR.addView(btn(n){try{reverb?.preset=v.toShort()}catch(e:Exception){};prefs().edit().putInt("reverb",v).apply()},LinearLayout.LayoutParams(0,-2,1f))}
  panelEq.addView(rowR)
  panelEq.addView(tv("🎨 ธีม / THEME",gold,16f))
  val themes=listOf("A น้ำเงินเข้ม","B ดำทอง","C นีออน","D ขาวสว่าง","E เรโทร")
  var rowT=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  themes.forEachIndexed{i,n->if(i==3){panelEq.addView(rowT);rowT=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}};rowT.addView(btn((if(i==THEME)"✓ " else "")+n){prefs().edit().putInt("themeIdx",i).apply();recreate()},LinearLayout.LayoutParams(0,-2,1f))}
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
