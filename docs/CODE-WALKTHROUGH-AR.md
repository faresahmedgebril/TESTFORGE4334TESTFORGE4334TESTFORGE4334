# شرح الكود — TESTFORGE

الشرح ده مرتبط بالنسخة الموجودة في فرع الإصلاح، ومبني على أسماء الكلاسات والـmethods الفعلية.

## 1. بداية تشغيل البرنامج

**MainApp.java** هو JavaFX entry point. عند تشغيله:

1. ينشئ Repository implementations مثل `JdbcUserRepository` و`JdbcProjectRepository`.
2. يربطها بالـServices مثل `AuthService` و`ProjectServiceImpl` و`ReportService`.
3. يعرض شاشة الدخول `LoginView`.
4. بعد نجاح الدخول، يستدعي `openWorkspace()` ويجهز الـNavigator والصفحات.

الهدف من فصل الإنشاء هنا إن كل Service يحصل على Repository واضح بدل ما الشاشة تنفذ SQL بنفسها.

## 2. تسجيل الدخول وقاعدة البيانات

- **DatabaseConnection:** نقطة الاتصال الوحيدة. تقرأ الإعدادات من JVM properties أو Environment Variables أو الملف `%USERPROFILE%\.testforge\database.properties`، وتستخدم إعدادات محلية افتراضية للتطوير.
- **JdbcUserRepository:** يبحث عن المستخدم ويقرأ `password_hash`.
- **AuthService:** يتحقق من الحقول، يوحد كتابة البريد الإلكتروني باستخدام `Locale.ROOT`، ويتأكد إن الحساب ACTIVE.
- **PasswordHasher:** يستخدم PBKDF2-HMAC-SHA256 مع Salt عشوائي، ثم يقارن الناتج باستخدام `MessageDigest.isEqual`.
- **AdminBootstrap:** أداة مستقلة لإنشاء أول Admin فقط لو جدول `users` فارغ.

## 3. التنقل بين الصفحات

- **Route:** enum بأسماء الصفحات مثل HOME وPROJECTS وTEST_RUNS وREPORTS.
- **Navigator:** يحتفظ بخريطة من Route إلى Page Factory.
- **NavigatorHost:** يرجع StackPane الموجود داخل Navigator.
- **SidebarView:** يعرض أزرار الصفحات ويرسل طلب التنقل إلى Navigator.
- **MainLayout:** يجمع Sidebar وTopBar ومكان عرض الصفحة.
- **TopBarView:** يربط البحث العام والإشعارات بالـServices بدل الرسائل الثابتة.

عند الانتقال لصفحة، الـNavigator ينشئ الـNode من Page Factory ويضعه داخل StackPane باستخدام `getChildren().setAll(page)`.

## 4. المشاريع واستخدام الـData Structures

**ProjectsView** هي واجهة عرض المشاريع وإنشائها وتغيير حالتها وفرزها.

**ProjectController** يستقبل طلبات الواجهة وينادي methods محددة من `ProjectService` مباشرة؛ لا يحتاج إلى Reflection أو تخمين أسماء methods.

**ProjectServiceImpl** يحتوي قواعد العمل والـcache، ويستخدم:
- DoublyLinkedList لتخزين المشاريع بالترتيب.
- CustomHashTable للعثور على المشروع بالـID.
- CustomStack لحفظ أوامر Undo.
- MaxHeap لفرز المشاريع بحسب العيوب المفتوحة.

أما **JdbcProjectRepository** فهو المسؤول عن SQL والحفظ والقراءة والتحديث من MySQL.

## 5. المتطلبات وحالات الاختبار والتشغيل والعيوب

**ModuleTableView** يبني جدولًا عامًا حسب `Route` ويستدعي `ModuleService`.

**ModuleService** يستقبل عمليات الصفحة ويمررها إلى **ModuleRepository**.

**JdbcModuleRepository** يحدد SQL المناسب لكل Route:
- REQUIREMENTS: المتطلبات مع اسم المشروع.
- TEST_SUITES: مجموعات الاختبار وعدد الحالات.
- TEST_CASES: حالات الاختبار وآخر نتيجة تنفيذ.
- TEST_RUNS: التشغيل ونتائجه الإجمالية.
- DEFECTS: العيوب وشدتها وأولويتها وحالتها.
- TEAM: المستخدمون والأدوار وحالة الحساب.

عمليات SQL الديناميكية للقيم تستخدم PreparedStatement. وأسماء الجداول والأعمدة في الحذف والتحديث تُختار من قائمة مسموح بها داخل الكود.

**TestRunsView** تقرأ صفوف التشغيل من `ModuleService.getRows(Route.TEST_RUNS)`، وتسمح بالبحث والتصفية داخل النتائج المعروضة.

## 6. Dashboard والتقارير والبحث والإشعارات

- **DashboardService** يحصل على ملخص التنفيذ والنشاط من `DashboardRepository` ويستخدم CircularQueue لترتيب أحدث الأنشطة.
- **JdbcDashboardRepository** يجمع أعداد PASS وFAIL وBLOCKED وNOT_RUN من `test_run_cases`، ويقرأ آخر أحداث `audit_logs`.
- **ReportService** ينظم بيانات ملخص التنفيذ والعيوب حسب الخطورة والتشغيلات الحديثة.
- **JdbcReportRepository** ينفذ استعلامات التقارير ويعيد Maps جاهزة للواجهة.
- **GlobalSearchService** يمرر عبارة البحث إلى `JdbcGlobalSearchRepository`، والذي يبحث في المشاريع والمتطلبات وحالات الاختبار والعيوب.
- **NotificationService** يقرأ الإشعارات غير المقروءة ويعلّم الإشعار كمقروء للمستخدم الحالي.

## 7. قاعدة البيانات

ملف `database/schema.sql` ينشئ قاعدة `testforge` والجداول والعلاقات والـIndexes. يجب تطبيقه قبل تشغيل AdminBootstrap أو التطبيق.

أهم العلاقات:
- Project واحد يحتوي Requirements وTest Suites وTest Cases وTest Runs وDefects.
- Test Suite يحتوي عدة Test Cases.
- Test Case يحتوي عدة Test Case Steps.
- Requirements وTest Cases بينهم علاقة Many-to-Many عن طريق `requirement_test_cases`.
- Test Run يحتوي عدة Test Run Cases.
- كل Test Run Case يشير إلى Test Case واحد.
- User ينشئ المشاريع ويبدأ Test Runs وينفذ Test Run Cases ويستقبل Notifications.

## 8. التشغيل

من جذر المشروع:

```bash
mvn clean verify
mvn javafx:run
```

قبل أول تشغيل، طبّق `database/schema.sql` وأنشئ أول Admin باستخدام `AdminBootstrap` من NetBeans أو IntelliJ.

## 9. حدود النسخة الحالية

- بعض استعلامات JDBC ما زالت تعمل مباشرة من JavaFX event handlers، وقد تجمد الواجهة مؤقتًا.
- استعادة كلمة المرور ليست خدمة آلية.
- Remember Email غير موصل بحفظ فعلي.
- integrations الخاصة بـJira وGitHub وPostman مجرد placeholders.
- توجد عمليات تعديل وحذف غير مكتملة لبعض الشاشات.
- يلزم إجراء اختبار يدوي كامل لواجهة JavaFX على Windows بعد إعداد قاعدة البيانات.
