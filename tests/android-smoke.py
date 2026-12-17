#!/usr/bin/env python3
"""Проверка установленного APK через adb и системный UIAutomator. Только тестовый эмулятор."""
import subprocess,sys,time,json,re,xml.etree.ElementTree as ET
from pathlib import Path
ADB=sys.argv[1] if len(sys.argv)>1 else 'adb'
ROOT=Path(__file__).resolve().parents[1]; SHOTS=ROOT/'docs/screenshots';SHOTS.mkdir(exist_ok=True)
PKG='by.bsu.arctan'; passed=[]
def cmd(*args):return subprocess.check_output([ADB,*args],text=True).strip()
def shell(*args):return cmd('shell',*args)
def tree():
 shell('uiautomator','dump','/sdcard/arctan-ui.xml')
 return ET.fromstring(shell('cat','/sdcard/arctan-ui.xml'))
def node(id=None,text=None):
 def find():
  for n in tree().iter('node'):
   if id and n.get('resource-id')== (id if ':' in id else PKG+':id/'+id):return n
   if text is not None and n.get('text')==text:return n
  return None
 n=find()
 if n is not None:return n
 for _ in range(3):shell('input','swipe','540','500','540','1600','180')
 n=find()
 if n is not None:return n
 for _ in range(4):
  shell('input','swipe','540','1600','540','500','180');n=find()
  if n is not None:return n
 raise AssertionError('UI node missing '+str(id or text))
def tap(id=None,text=None):
 n=node(id,text);v=list(map(int,re.findall(r'\d+',n.get('bounds'))));shell('input','tap',str((v[0]+v[2])//2),str((v[1]+v[3])//2));return n

def enter(value):
 tap('input_x');shell('input','keycombination','113','29');shell('input','keyevent','67')
 if value:shell('input','text',value)
 shell('input','keyevent','4')
def calculate(value):enter(value);tap('calculate')
def has_result(text):
 actual=node('result').get('text');assert text in actual,(text,actual)
def check(name):passed.append(name);print('PASS',name,flush=True)
def screenshot(name):
 with (SHOTS/name).open('wb') as f:subprocess.run([ADB,'exec-out','screencap','-p'],stdout=f,check=True)
def history():
 time.sleep(0.5)
 xml=shell('run-as',PKG,'cat','shared_prefs/arctan_history.xml')
 for x in ET.fromstring(xml):
  if x.get('name')=='calculations':return json.loads(x.text)
 return []
shell('pm','clear',PKG);shell('am','start','-n',PKG+'/.MainActivity');time.sleep(2)
calculate('0');has_result('0.000000');check('Ноль допустим: arctan(0)=0')
calculate('1');has_result('0.785398');check('arctan(1) в радианах')
tap('unit_degrees');has_result('45.000000');check('RadioButton переключает результат в градусы')
calculate('-1');has_result('-45.000000');check('Отрицательные аргументы допустимы')
screenshot('graph.png')
for _ in range(3):shell('input','swipe','540','500','540','1600','180')
screenshot('main.png')
for value in ['', 'abc','NaN','1e309']:
 calculate(value);assert node('error').get('text');assert 'не вычислен' in node('result').get('text')
check('Пустой ввод, текст, NaN и переполнение отклонены')
screenshot('error.png')
calculate('0,5');has_result('26.565051');check('Десятичная запятая')
calculate('1e3');has_result('89.942704');check('Научная запись')
calculate('1');tap('precision_spinner');tap(text='4 знака');has_result('45.0000');check('Spinner меняет точность')
before=len(history());tap('save_history');calculate('2');assert len(history())==before;check('CheckBox отключает запись истории')
tap('save_history');calculate('3');assert len(history())==before+1;check('История содержит успешные вычисления')
shell('input','swipe','850','1000','150','1000','300');assert node('history_list') is not None;check('Жест влево открывает HistoryActivity')
screenshot('history.png')
shell('am','force-stop',PKG);shell('am','start','-n',PKG+'/.MainActivity');time.sleep(1)
assert len(history())==before+1;check('История сохраняется после перезапуска процесса')
calculate('1');tap('unit_degrees');has_result('45.')
shell('settings','put','system','accelerometer_rotation','0');shell('settings','put','system','user_rotation','1');time.sleep(2)
has_result('45.');check('Результат и единица сохранены при повороте')
screenshot('landscape.png');shell('settings','put','system','user_rotation','0');time.sleep(1)
shell('input','swipe','850','1000','150','1000','300');node('history_list')
shell('input','swipe','150','1000','850','1000','300');node('input_x');check('Жест вправо возвращает к калькулятору')
shell('input','swipe','850','1000','150','1000','300');tap('clear_history');tap('android:id/button1');assert len(history())==0;node('history_empty');check('Очистка истории с подтверждением')
screenshot('empty-history.png')
meta={'device':shell('getprop','ro.product.model'),'android':shell('getprop','ro.build.version.release'),'api':shell('getprop','ro.build.version.sdk'),'tests':passed}
(ROOT/'docs/android-test-results.json').write_text(json.dumps(meta,ensure_ascii=False,indent=2));print(json.dumps(meta,ensure_ascii=False,indent=2))
