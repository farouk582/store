<div dir="rtl">

# Store: مخزن محل كمبيوتر

REST API بـ Spring Boot و JPA و PostgreSQL: أقسام (`categories`) وموردين (`suppliers`) ومنتجات (`products`).
نفس طبقات `eventia`: `model` ← `repository` ← `service` ← `web` (controllers + dto)، و `GlobalExceptionHandler` واحد للأخطاء.

## المطلوب قبل التشغيل

- **JDK 21** (الـ `pom.xml` مضبوط على 21).
- **PostgreSQL** على البورت 5432.

## ١. الداتابيز

من PowerShell (غيّر `18` لإصدارك، وهيسألك على باسورد `postgres`):

<div dir="ltr">

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -c "CREATE USER store WITH PASSWORD 'store';" -c "CREATE DATABASE store OWNER store;"
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -U store -d store -f db\schema.sql
```

</div>

التاني بيشغّل `db/schema.sql` (الجداول + صفّين في كل جدول) **وإنت داخل بالـ user `store`**.
لو هتستخدم اسم أو باسورد تاني، غيّره في `src/main/resources/application.properties`:

<div dir="ltr">

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/store
spring.datasource.username=store
spring.datasource.password=store
spring.jpa.hibernate.ddl-auto=validate
```

</div>

## ٢. التشغيل من IntelliJ (Maven)

1. **File ← Open**، واختار فولدر `store` (اللي فيه `pom.xml`)، و **Trust Project**.
2. استنى Maven يخلّص تنزيل الـ dependencies (محتاج نت أول مرة).
3. **File ← Project Structure ← Project SDK** = JDK 21.
4. افتح `StoreApplication` ودوس السهم الأخضر. أو من Maven: `store ← Plugins ← spring-boot ← spring-boot:run`.

أو من الـ terminal: `./mvnw spring-boot:run`

لما يشتغل هتلاقي في اللوج `Started StoreApplication`، و **`ddl-auto=validate`** يعني لو أي entity مش شبه الجدول التطبيق مش هيقوم.

## ٣. التجربة

- **Swagger:** http://localhost:8080/swagger-ui.html
- **`requests.http`:** كل الـ endpoints وحالة لكل error (IntelliJ Ultimate).
- **`store.postman_collection.json`:** استورده في Postman (Import).

## الـ endpoints

| | |
| --- | --- |
| `/api/categories` | GET، GET `/{id}`، POST، PUT `/{id}`، DELETE `/{id}`، GET `/{id}/products` |
| `/api/suppliers` | GET، GET `/{id}`، POST، PUT `/{id}`، DELETE `/{id}`، GET `/{id}/products` |
| `/api/products` | GET، GET `/{id}`، POST، PUT `/{id}`، DELETE `/{id}` |
| `POST /api/products/{id}/sell` | `{"quantity": 5}`: البيع، والـ stock بيقل |
| `POST /api/products/{id}/restock` | `{"quantity": 10}`: التوريد، والـ stock بيزيد |

المنتج بيتبعت معاه `categoryId` و `supplierId`. الـ response بتاع القسم فيه `productCount` و `inventoryValue` (السعر × الكمية لكل منتجات القسم).

## الـ rules (409)

1. مفيش منتجين بنفس الاسم. (`ProductService.create/update`)
2. مينفعش تبيع كمية أكبر من الـ stock. (`ProductService.sell`)
3. السعر ميتغيّرش أكتر من النص مرة واحدة، لا زيادة ولا نقص. (`ProductService.update`)
4. مفيش قسمين بنفس الاسم. (`CategoryService`)
5. مفيش موردين بنفس الاسم. (`SupplierService`)

وكمان: مينفعش تمسح قسم أو مورد لسه فيه منتجات بتشاور عليه: 409 بدل 500.

الأخطاء كلها بنفس الشكل: `status` و `error` و `message` و `fields` (في الـ 400 بس) و `timestamp`.

## الـ commits

`commit-steps.sh` بيعمل الـ commits خطوة خطوة بنفس ترتيب الطبقات. من Git Bash جوّه الفولدر:

<div dir="ltr">

```bash
bash commit-steps.sh
git remote add origin <repo-url>
git push -u origin main
```

</div>

</div>
