#!/usr/bin/env python3
"""Build two evidence-backed PDF reports. Default requires captured UI and verification.json."""
from pathlib import Path
import argparse,json
from xml.sax.saxutils import escape
from reportlab.platypus import SimpleDocTemplate,Paragraph,Spacer,PageBreak,Table,TableStyle,Image,KeepTogether,Preformatted
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_CENTER,TA_RIGHT
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from PIL import Image as PILImage

ROOT=Path('/home/dmitry-udovin/универ/ТП/лаб8-9')
OUT=ROOT/'docs'
DEST=OUT
REPO='https://github.com/dmitry-udovin/tp-lab8-9-arctan'
FONTS=Path('/usr/share/fonts/liberation-sans-fonts')
for n,f in [('Body','LiberationSans-Regular.ttf'),('Bold','LiberationSans-Bold.ttf'),('Italic','LiberationSans-Italic.ttf')]:pdfmetrics.registerFont(TTFont(n,str(FONTS/f)))
pdfmetrics.registerFontFamily('Body',normal='Body',bold='Bold',italic='Italic',boldItalic='Bold')
pdfmetrics.registerFont(TTFont('Code','/usr/share/fonts/liberation-mono-fonts/LiberationMono-Regular.ttf'))
STYLE={
 'body':ParagraphStyle('body',fontName='Body',fontSize=11,leading=13,spaceAfter=6),
 'heading':ParagraphStyle('heading',fontName='Bold',fontSize=15,leading=18,spaceBefore=9,spaceAfter=10,keepWithNext=True),
 'center':ParagraphStyle('center',fontName='Body',fontSize=12,leading=16,alignment=TA_CENTER,spaceAfter=5),
 'author':ParagraphStyle('author',fontName='Body',fontSize=12,leading=16,alignment=TA_RIGHT,spaceAfter=5),
 'caption':ParagraphStyle('caption',fontName='Italic',fontSize=9,leading=12,alignment=TA_CENTER,spaceAfter=8),
 'small':ParagraphStyle('small',fontName='Body',fontSize=9.5,leading=12,spaceAfter=6),
 'code':ParagraphStyle('code',fontName='Code',fontSize=9,leading=12,spaceAfter=10),
 'cell':ParagraphStyle('cell',fontName='Body',fontSize=10,leading=12),
}
def p(t,style='body'):return Paragraph(t,STYLE[style])
def h(t):return p(t,'heading')
def code(t):return Preformatted(t,STYLE['code'])
def cover(n,title):return [Spacer(1,22),p('Белорусский государственный университет','center'),p('Факультет прикладной математики и информатики','center'),p('Кафедра технологий программирования','center'),Spacer(1,30),p('<b>ОТЧЕТ</b>','center'),p(f'о выполнении лабораторной работы № {n}','center'),p('по дисциплине «Технологии программирования»','center'),Spacer(1,16),p(title,'center'),p('«Вычисление арктангенса»','center'),p('Вариант 3, подгруппа 8а','center'),Spacer(1,138),p('Выполнил:<br/>студент 3 курса, группы 8<br/>Вдовин Дмитрий Евгеньевич','author'),Spacer(1,105),p('Минск, 2026','center'),PageBreak()]
def fig(names,caption,height=265):
 images=[]
 for name in names:
  path=OUT/'screenshots'/name
  if not path.is_file():continue
  with PILImage.open(path) as im:w,hh=im.size
  scale=min((475/max(1,len(names)))/w,height/hh)
  images.append(Image(str(path),width=w*scale,height=hh*scale))
 if not images:return p('Снимки интерфейса будут добавлены после проверки APK.','small')
 row=Table([images],colWidths=[475/len(images)]*len(images));row.setStyle(TableStyle([('ALIGN',(0,0),(-1,-1),'CENTER'),('VALIGN',(0,0),(-1,-1),'TOP')]))
 return KeepTogether([row,Spacer(1,6),p(caption,'caption')])
def table(rows,widths=(100,375)):
 t=Table([[p(str(x),'cell') for x in row] for row in rows],colWidths=widths,hAlign='LEFT',repeatRows=1)
 t.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),colors.HexColor('#e8edf3')),('GRID',(0,0),(-1,-1),.5,colors.HexColor('#bdc7d2')),('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),8),('RIGHTPADDING',(0,0),(-1,-1),8),('TOPPADDING',(0,0),(-1,-1),7),('BOTTOMPADDING',(0,0),(-1,-1),7)]));return t

def sources():return [h('Источники'),p('1. Задание «Лабораторная работа № 8. Мобильное приложение. Java», общее задание и вариант 3 подгруппы 8а. Тема отчёта № 9 задана отдельно: «Разработка мобильного приложения».','small'),p('2. Oracle. Java SE, java.lang.Math: <link color="blue" href="https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html#atan(double)">Math.atan(double), Math.toDegrees(double)</link>.','small'),p('3. Android Developers: <link color="blue" href="https://developer.android.com/reference/android/app/Activity">Activity</link>, <link color="blue" href="https://developer.android.com/reference/android/view/GestureDetector">GestureDetector</link>, <link color="blue" href="https://developer.android.com/reference/android/content/SharedPreferences">SharedPreferences</link>.','small')]
def repo():return p(f'Исходный проект: <link color="blue" href="{REPO}">{REPO}</link>. Репозиторий приватный; для проверки преподавателю требуется доступ. Оба отчёта относятся к одному приложению.')
def foot(canvas,doc):
 if doc.page>1:
  canvas.setFont('Body',9);canvas.setFillColor(colors.HexColor('#555555'));canvas.drawCentredString(A4[0]/2,27,str(doc.page))
def evidence(v):
 rows=[]
 for key,label in [('build','Сборка APK'),('emulator','Среда запуска'),('unit_assertions','Проверки математики'),('ui_tests','Проверки интерфейса')]:
  value=v.get(key)
  if isinstance(value,list):value='; '.join(map(str,value))
  elif isinstance(value,dict):value='; '.join(f'{k}: {val}' for k,val in value.items())
  if value is not None:rows.append(p(f'<b>{label}:</b> {escape(str(value))}'))
 return rows or [p('Результаты сборки и запуска фиксируются после проверки приложения.')]
def build(n,story):
 f=DEST/f'ТП-лабораторная-{n}-отчёт.pdf';SimpleDocTemplate(str(f),pagesize=A4,leftMargin=55,rightMargin=55,topMargin=46,bottomMargin=44,title=f'Лабораторная работа № {n}',author='Вдовин Дмитрий Евгеньевич').build(story,onFirstPage=foot,onLaterPages=foot);print(f)
def main():
 global DEST
 args=argparse.ArgumentParser();args.add_argument('--draft',action='store_true');args=args.parse_args();OUT.mkdir(parents=True,exist_ok=True)
 if args.draft:
  DEST=Path('/home/dmitry-udovin/универ/tmp/lab8-9/draft-reports');DEST.mkdir(parents=True,exist_ok=True)
 vf=OUT/'verification.json'
 v=json.loads(vf.read_text()) if vf.exists() else {}
 if not args.draft:
  required=[OUT/'screenshots'/x for x in ['main.png','error.png','history.png']]
  if not vf.exists() or any(not f.is_file() for f in required):raise SystemExit('Missing real screenshots or docs/verification.json; final generation refused.')
 s=cover(8,'Мобильное приложение. Java')
 s += [h('1. Цель работы и индивидуальное задание'),p('Разработать Android-приложение на Java, которое вычисляет арктангенс введённого числа. Освоить обработку кнопок, текстовых полей, переключателей, списков и переходов между Activity. Вариант 3 подгруппы 8а: вычисление тригонометрической функции arctan(x).'),p('В предоставленном файле перечислены требования к лабораторной № 8. Отдельного раздела с условиями № 9 нет; по заданию пользователя № 9 оформляется как итоговая разработка работающего мобильного приложения. Здесь описаны математическая постановка, элементы интерфейса и их реализация.'),h('2. Математическая модель'),p('Арктангенс возвращает угол y, для которого tan(y) = x, в главной ветви. Для конечного действительного x математический результат находится между −π/2 и π/2 радиан, или между −90° и 90°. Для вычисления используется Math.atan(x), перевод в градусы выполняется Math.toDegrees(y).'),p('Ноль и отрицательные числа допустимы: arctan(0) = 0, arctan(−1) = −π/4. Поэтому общий пункт об отклонении таких чисел применяется только к вариантам, где они запрещены. В формуле arctan(x) нет деления на вводимое число: деление на ноль не является отдельной вычислительной операцией этого варианта.'),table([['Вход x','Ожидаемый результат'],['0','0 радиан; 0 градусов'],['1','π/4 ≈ 0,785398 радиан; 45 градусов'],['−1','−π/4 ≈ −0,785398 радиан; −45 градусов'],['√3','π/3 ≈ 1,047198 радиан; 60 градусов']]),Spacer(1,10),p('Приложение использует тип double. Округление до 4, 6 или 10 знаков относится к отображению, а не к изменению математического метода. Для очень больших аргументов двоичный результат может округлиться к ближайшему представлению ±π/2; это ограничение конечной точности double.'),PageBreak()]
 s += [h('3. Структура приложения'),p('MainActivity содержит ввод аргумента, выбор единиц, точности и режима сохранения, результат и график. HistoryActivity содержит сохранённые вычисления, справочные сведения и действия с историей. Класс Calculator отделяет разбор ввода и математику от Android-интерфейса, поэтому его можно проверять на JVM.'),fig(['main.png','history.png'],'Рисунок 1. Главная Activity и экран истории.',270),h('4. Элементы управления'),table([['Элемент','Назначение'],['EditText','Ввод x, поддержка десятичной точки или запятой и экспоненциальной записи.'],['TextView','Заголовки, пояснения, сообщение об ошибке и результат.'],['Button','Вычисление, очистка и переход к истории.'],['RadioButton','Выбор радиан или градусов результата. Аргумент x является числом, а не углом ввода.'],['CheckBox','Разрешение сохранения вычисления в историю.'],['Spinner','Выбор числа знаков после запятой: 4, 6 или 10.']]),PageBreak()]
 s += [h('5. Обработка ввода и вычисление'),p('Calculator.parse проверяет непустой ввод, нормализует запятую в точку и допускает запись вида −0,5, .5 или 1e3. Строки с буквами, NaN, Infinity, выражениями вроде 1/0, несколько разделителей, переполнение и ненулевое число, потерянное до нуля при преобразовании в double, отклоняются с пояснением.'),code('double x = Calculator.parse(input);\ndouble y = Calculator.calculate(x, degrees);\nString output = Calculator.format(y, precision);'),p('Результат не вычисляется из ошибочного ввода. В случае корректного числа выполняется Math.atan; при выбранных градусах результат преобразуется в градусы. Для очень малых ненулевых результатов применяется экспоненциальная запись, чтобы форматирование не превращало их в видимый ноль.'),fig(['error.png'],'Рисунок 2. Обработка недопустимого ввода.',230),h('6. Жесты, графика и анимация'),p('Свайп влево с главного экрана открывает историю, свайп вправо из истории возвращает к вычислению. Жесты дополняют обычные кнопки навигации. График функции рисуется собственным View на Canvas: кривая, координатные оси и положение вычисленной точки. После расчёта результат выделяется анимацией.'),PageBreak()]
 s += [h('7. Соответствие общему заданию'),table([['Пункт','Реализация для варианта arctan(x)'],['1','0 и отрицательные x разрешены областью определения; недопустимые строки и нечисловые значения отклоняются.'],['2','Деление на вводимый аргумент отсутствует. Запись 1/0 отклоняется как неверный числовой ввод.'],['3–4','Обработка кнопок, EditText и TextView на главном экране и экране истории.'],['5','RadioButton единиц и CheckBox сохранения истории.'],['6','MainActivity и HistoryActivity.'],['7','Жесты перехода между экранами.'],['Дополнительно','Spinner точности, график Canvas, анимация результата.']]),Spacer(1,10),h('8. Проверка реализации'),*evidence(v),p('В математических проверках используются известные значения, допустимые отрицательные аргументы и ноль, десятичная запятая, экспоненциальная запись, ошибочные строки, монотонность, нечётность и форматирование. Проверки интерфейса и снимки отражают фактический запуск собранного APK.'),h('9. Вывод'),p('Подготовлено приложение для вычисления арктангенса по варианту 3 подгруппы 8а. Математика вынесена в отдельный класс; интерфейс использует обязательные элементы Android и несколько Activity. Дополнительно реализованы история, жесты, выбор точности, график и анимация.'),repo(),*sources()]
 build(8,s)
 s=cover(9,'Разработка мобильного приложения')
 s += [h('1. Цель и результат разработки'),p('Реализовать и проверить работающее мобильное приложение «Арктангенс» для Android на Java. Приложение принимает действительный аргумент x, вычисляет arctan(x), показывает результат в радианах или градусах и сохраняет вычисления по желанию пользователя. Индивидуальный вариант — 3, подгруппа 8а.'),p('Лабораторная № 9 продолжает решение № 8 и описывает итоговую программу: структуру исходников, пользовательские сценарии, хранение состояния, проверку и запуск. Оба отчёта относятся к одному проекту и репозиторию.'),h('2. Архитектура и исходные файлы'),table([['Компонент','Ответственность'],['MainActivity','Создание интерфейса калькулятора, обработка ввода, единиц, точности, сохранения и вычисления.'],['Calculator','Разбор строк, проверка конечности double, Math.atan, перевод единиц и форматирование.'],['HistoryActivity','Показ истории и справки, возврат к аргументу из выбранной записи.'],['GraphView','Рисование графика и выбранной точки на Canvas.'],['Хранилище истории','SharedPreferences и JSON, ограниченный локальный список записей.'],['AndroidManifest','Объявление двух Activity и главной точки запуска.']]),Spacer(1,10),p('Приложение работает локально и не требует сетевого соединения для вычисления. Минимальный уровень Android — API 23; проект компилируется с compileSdk 35. Интерфейс использует стандартные Android-компоненты без AndroidX.'),PageBreak()]
 s += [h('3. Сценарий вычисления'),p('Пользователь вводит x, выбирает радианы или градусы и точность отображения. Флажок сохранения определяет, добавлять ли успешный расчёт в историю. После нажатия «Вычислить» приложение проверяет строку, рассчитывает значение и обновляет результат и график.'),fig(['main.png','graph.png'],'Рисунок 1. Работающий калькулятор и график арктангенса.',300),p('Примеры для демонстрации: x = 1 даёт 45°; x = −1 даёт −45°; x = 0 даёт 0. Для радиан x = 1 даёт приблизительно 0,785398 при точности 6 знаков. Строка с десятичной запятой обрабатывается так же, как с точкой.'),h('4. Проверка ошибок'),p('Пустой ввод, нечисловые строки, NaN, бесконечность и выход за представимый диапазон double сопровождаются понятным сообщением. Ноль и отрицательные числа не блокируются: они входят в область определения арктангенса. Ввод не интерпретируется как арифметическое выражение, поэтому 1/0 не выполняется и отклоняется.'),PageBreak()]
 s += [h('5. История и состояние экрана'),p('При включённом CheckBox успешное вычисление записывается локально. История содержит аргумент, результаты в двух единицах и время расчёта. Нажатие на запись позволяет использовать её аргумент повторно. Очистка истории требует подтверждения.'),fig(['history.png','error.png'],'Рисунок 2. История вычислений и сообщение об ошибке.',275),p('Текущее содержимое калькулятора сохраняется при пересоздании Activity: введённая строка, единицы, точность, положение флажка и наличие результата. История сохраняется отдельно в SharedPreferences и восстанавливается после повторного запуска. Данные не отправляются на сервер.'),h('6. Навигация и дополнительные возможности'),p('Между двумя Activity можно переходить кнопками и горизонтальными жестами. Собственный Canvas-компонент показывает график y = arctan(x); выделение результата анимацией помогает заметить обновление. Spinner меняет точность отображения. Эти возможности соответствуют дополнительным пунктам общего задания.'),PageBreak()]
 s += [h('7. Проверка готового приложения'),*evidence(v),table([['Сценарий','Контрольный результат'],['x = 0','Корректный нулевой результат, без сообщения о недопустимости.'],['x = 1, градусы','45 с выбранным количеством знаков.'],['x = −1, градусы','−45; отрицательный аргумент допустим.'],['x = 1, радианы','Около 0,785398 при 6 знаках.'],['Неверная строка','Пояснение об ошибке вместо вычисления.'],['История','Сохранение при установленном флажке, повторное использование записи.'],['Переходы','Обе Activity доступны через навигацию и жесты.']]),Spacer(1,10),h('8. Запуск для демонстрации'),p('Установить подготовленный APK на Android-устройство или запустить проект в Android Studio на эмуляторе API 23 и выше. При использовании ADB выполнить установку APK и запустить главную Activity. Точный путь APK и команды приведены в README проекта.'),code('adb install -r dist/arctan-debug.apk\nadb shell am start -n by.bsu.arctan/.MainActivity'),p('Порядок показа: 1) вычислить arctan(1) в радианах; 2) переключить градусы; 3) проверить −1 и 0; 4) ввести ошибочную строку; 5) изменить точность; 6) открыть историю свайпом и повторить запись; 7) продемонстрировать график и очистку истории.'),h('9. Вывод'),p('Разработано мобильное приложение для вычисления арктангенса. Готовая программа объединяет математическую модель, обработку ввода, навигацию, сохранение истории и графическое представление. Результаты сборки и проверки приведены выше, исходники доступны в общем репозитории.'),repo(),*sources()]
 build(9,s)
if __name__=='__main__':main()
