# هياكل البيانات في TESTFORGE — شرح عملي

المشروع يستخدم خمس هياكل بيانات مكتوبة يدويًا. كل واحدة لها وظيفة مختلفة؛ هي مش بديل لقاعدة البيانات، لكنها بتساعد في تنظيم البيانات داخل الذاكرة وتنفيذ بعض العمليات بكفاءة.

## 1. DoublyLinkedList<T> — القائمة المترابطة المزدوجة

كل عنصر Node بيخزن:
- القيمة `data`
- مؤشر للعنصر السابق `previous`
- مؤشر للعنصر التالي `next`

القائمة بتحتفظ بمؤشرين أساسيين:
- `head`: أول عنصر.
- `tail`: آخر عنصر.

**استخدامها في TESTFORGE:** `ProjectServiceImpl` بيحتفظ بنسخة مرتبة من المشاريع في `projectList`. ده بيسمح له يمر على المشاريع بالترتيب ويرجع Snapshot عن طريق `toList()`.

**العمليات والتعقيد:**

| العملية | التعقيد | السبب |
|---|---:|---|
| addFirst / addLast | O(1) | تعديل مؤشرات الرأس أو الذيل فقط |
| removeFirst | O(1) | فصل أول Node |
| get(index) | O(n) | لازم نتحرك بين العقد |
| remove(predicate) | O(n) | نبحث عن العقدة المطابقة قبل فصلها |
| toList / clear | O(n) | المرور على العناصر |

ميزة القائمة المزدوجة إن حذف Node معروفة بيكون O(1)، لأنها بتعرف السابق والتالي. لكن الوصول لعنصر برقم index مش O(1) زي ArrayList.

**مثال:**

```java
DoublyLinkedList<String> projects = new DoublyLinkedList<>();
projects.addLast("TESTFORGE");
projects.addLast("Security Portal");
projects.addFirst("QA Workspace");

projects.remove(name -> name.equals("Security Portal"));
System.out.println(projects.toList());
```

## 2. CustomHashTable<K,V> — جدول التجزئة

الجدول بيحتوي Array اسمها `buckets`. كل مفتاح بيتحوّل إلى رقم باستخدام `hashCode()`، وبعدها الرقم بيتحوّل إلى index داخل الـArray.

لو مفتاحين وصلوا لنفس الـbucket، بيتم التعامل مع التصادم باستخدام *Separate Chaining*: كل bucket ممكن تحتوي سلسلة Nodes مرتبطة ببعض.

لما نسبة العناصر إلى عدد الـbuckets تتجاوز 0.75، الجدول بيضاعف السعة ويعيد توزيع العناصر (*rehashing*).

**استخدامها في TESTFORGE:** `ProjectServiceImpl` بيستخدم `projectIndex` للبحث عن مشروع باستخدام `projectId` بدل ما يلف على القائمة كلها.

| العملية | المتوسط | أسوأ حالة |
|---|---:|---:|
| put | O(1) | O(n) |
| get | O(1) | O(n) |
| containsKey | O(1) | O(n) |
| remove | O(1) | O(n) |
| resize | O(n) | O(n) |

أسوأ حالة بتحصل لما عدد كبير من المفاتيح يتجمع في نفس الـbucket.

**مثال:**

```java
CustomHashTable<Long, String> projectNames = new CustomHashTable<>();
projectNames.put(101L, "TESTFORGE");
projectNames.put(102L, "Bug Tracker");

String name = projectNames.get(101L);
```

## 3. CustomStack<T> — المكدس

الـStack بيشتغل بمبدأ **LIFO — Last In, First Out**: آخر عنصر يدخل هو أول عنصر يخرج.

التطبيق بيستخدم Array اسمها `elements`، والمتغير `top` بيحدد مكان آخر عنصر. لما الـArray تتملي، بنكبرها للضعف.

**استخدامها في TESTFORGE:** `ProjectServiceImpl` بيحفظ أوامر التراجع `UndoAction` داخل `undoStack`. لما المستخدم يضغط Undo، آخر تغيير يتم عكسه أولًا.

| العملية | التعقيد |
|---|---:|
| push | O(1) amortized |
| pop | O(1) |
| peek | O(1) |
| isEmpty / size | O(1) |

الـpush يعتبر O(1) في المتوسط؛ لحظة توسيع الـArray نفسها بتحتاج O(n).

**مثال:**

```java
CustomStack<String> history = new CustomStack<>();
history.push("Create project");
history.push("Change status");

String lastAction = history.pop(); // Change status
```

## 4. MaxHeap<T> — الكومة العظمى

الـHeap شجرة ثنائية كاملة، لكن متخزنة داخل `ArrayList` بدل Nodes منفصلة.

لأي عنصر في index اسمه `i`:
- الأب: `(i - 1) / 2`
- الابن الأيسر: `2 * i + 1`
- الابن الأيمن: `2 * i + 2`

في MaxHeap، قيمة الأب حسب الـComparator لازم تكون أكبر من أو تساوي قيمة أبنائه. لذلك أعلى عنصر موجود دائمًا في الجذر index صفر.

**استخدامها في TESTFORGE:** `ProjectServiceImpl.sortByDefects()` بتدخل المشاريع في `MaxHeap<Project>` بترتيب `openDefectCount`. بعد كده `poll()` بيرجع المشروع صاحب أكبر عدد من العيوب المفتوحة كل مرة.

| العملية | التعقيد |
|---|---:|
| offer | O(log n) |
| poll | O(log n) |
| peek | O(1) |

**مثال:**

```java
MaxHeap<Integer> priorities = new MaxHeap<>(Integer::compare);
priorities.offer(2);
priorities.offer(9);
priorities.offer(5);

System.out.println(priorities.poll()); // 9
```

## 5. CircularQueue<T> — الطابور الدائري

الـQueue بيشتغل بمبدأ **FIFO — First In, First Out**: أول عنصر يدخل هو أول عنصر يخرج.

الـCircularQueue بيخزن العناصر في Array، ويحسب مكان الإضافة باستخدام:

```text
rear = (front + size) % capacity
```

استخدام باقي القسمة `%` بيخلي المؤشر يرجع لبداية الـArray بعد آخر خانة، بدل ما نحتاج نحرك كل العناصر.

**استخدامها في TESTFORGE:** `DashboardService` بيحط آخر عناصر النشاط داخل طابور حجمه الابتدائي 8، وبيعرضها بالترتيب. النسخة الحالية بتوسع السعة لما تتملي بدل ما تمسح العنصر الأقدم بصمت.

| العملية | التعقيد |
|---|---:|
| enqueue | O(1) amortized |
| dequeue | O(1) |
| peek | O(1) |
| toList | O(n) |

**مثال:**

```java
CircularQueue<String> activities = new CircularQueue<>(3);
activities.enqueue("Project created");
activities.enqueue("Test run started");
activities.enqueue("Defect reported");

String first = activities.dequeue(); // Project created
```

## إزاي الخمس هياكل بتشتغل مع بعض؟

```text
ProjectServiceImpl
    ├── DoublyLinkedList<Project>  → ترتيب وتخزين قائمة المشاريع
    ├── CustomHashTable<Long,Project> → الوصول للمشروع بالـID
    ├── CustomStack<UndoAction> → التراجع عن آخر تغيير
    └── MaxHeap<Project> → ترتيب المشاريع حسب عدد العيوب المفتوحة

DashboardService
    └── CircularQueue<ActivityItem> → أحدث الأنشطة بترتيب FIFO
```

الخلاصة: الـLinked List بتنظم القائمة، والـHash Table بتسرّع البحث بالمفتاح، والـStack بيدعم Undo، والـHeap بيساعد في ترتيب الأولويات، والـQueue بينظم الأحداث بترتيب الوصول.
