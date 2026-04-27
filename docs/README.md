# 图书管理系统（SpringBoot+JPA+Thymeleaf）实验提交说明
## 一、开发环境
| 工具/组件       | 版本号       |
|----------------|--------------|
| JDK            | 26           |
| MySQL          | 9.6.0        |
| IntelliJ IDEA  | 2025.3       |
| SpringBoot     | 3.5.x        |
| Maven          | 3.8.8        |

## 二、实验步骤
### 2.1 整体操作流程
1. **项目创建**：通过IDEA的Spring Initializr创建Maven项目，配置Group为`com.example`、Artifact为`jpa-book-crud`，勾选Spring Web、Spring Data JPA、MySQL Driver、Thymeleaf核心依赖。
2. **数据库初始化**：在MySQL客户端执行建库、建表、插入测试数据的SQL语句，创建`book_db`数据库和`book`表。
3. **配置文件编写**：修改`src/main/resources/application.yml`，配置数据库连接信息、JPA（显示SQL、自动更新表结构）、Thymeleaf（关闭缓存、编码UTF-8）等核心参数。
4. **代码分层开发**：依次编写Book实体类（映射数据库表）、BookRepository（数据访问层）、BookService（业务逻辑层）、BookController（控制层），最后编写Thymeleaf视图页面。
5. **功能测试**：启动项目，访问`http://localhost:8080/`，逐一测试新增、查询、修改、删除功能，验证页面和数据库一致性。

### 2.2 三层架构设计思路与各层职责
#### 设计思路
三层架构（Controller-Service-Repository）的核心是**解耦**，将「请求处理、业务逻辑、数据操作」拆分到不同层级，降低代码耦合度，便于维护和扩展：
- 数据访问层（Repository）专注于和数据库交互，屏蔽底层存储细节；
- 业务逻辑层（Service）作为中间层，封装业务规则，避免控制层直接操作数据库；
- 控制层（Controller）专注于前端交互，只负责接收请求、调用业务逻辑、返回视图。

#### 各层核心职责
| 层级           | 核心职责                                                                 | 关键实现                                                                 |
|----------------|--------------------------------------------------------------------------|--------------------------------------------------------------------------|
| Repository（数据访问层） | 负责数据持久化操作，仅封装数据库交互逻辑，不处理任何业务规则               | 编写`BookRepository`接口，继承`JpaRepository<Book, Integer>`，直接复用JPA内置的`findAll()`、`findById()`、`save()`、`deleteById()`等CRUD方法，无需自定义SQL。 |
| Service（业务逻辑层）| 封装图书CRUD的业务逻辑，作为Controller和Repository的桥梁，统一处理业务规则 | 编写`BookService`类并注入`BookRepository`，实现`findAllBooks()`、`findBookById()`等方法，对Repository方法做兜底（如避免返回null），后续可扩展复杂业务逻辑（如价格校验）。 |
| Controller（控制层）| 接收前端HTTP请求，调用Service处理业务，通过Model传递数据给Thymeleaf视图，或重定向页面 | 编写`BookController`类，定义首页跳转（`/`）、新增/修改页面跳转（`/book/toAdd`/`/book/toUpdate/{id}`）、表单提交处理（`/book/add`/`/book/update`）、删除操作（`/book/delete/{id}`）等方法，专注请求响应和页面交互。 |

## 三、测试结果
### 3.1 新增图书测试
- **页面操作**：访问首页点击「新增图书」，填写标题（《SpringBoot实战》）、作者（张三）、出版社（机械工业出版社）、价格（59.9）、图片地址（`https://test.com/book.jpg`），点击提交。
- **页面结果**：表单提交后自动重定向至首页，首页表格中显示新增的图书数据，所有字段与填写内容一致。
- **数据库结果**：执行`SELECT * FROM book;`，新增行的`id`自增生成，`title`/`author`/`publisher`/`price`/`imgUrl`字段与提交内容完全匹配。
- **截图说明**：
    - 截图1：新增图书页面表单填写完成的状态；
    - 截图2：首页展示新增图书数据的列表；
    - 截图3：MySQL客户端查询`book`表显示新增数据。

### 3.2 查询图书测试
- **查询所有**：访问`http://localhost:8080/`，首页表格完整展示所有图书（含初始数据和新增数据），无数据时显示「暂无图书数据，点击上方新增图书」提示。
- **查询单个**：点击某图书的「修改」按钮，跳转至修改页面，所有输入框正确回显该图书的`id`、`title`、`author`、`publisher`、`price`、`imgUrl`数据，无空值或错误。
- **数据库结果**：执行`SELECT * FROM book WHERE id = {目标ID};`，查询结果与页面回显数据完全一致。
- **截图说明**：
    - 截图4：首页展示所有图书的完整列表；
    - 截图5：修改页面回显单本图书数据的状态；
    - 截图6：MySQL客户端查询单本图书的结果。

### 3.3 修改图书测试
- **页面操作**：在修改页面将价格改为69.9、出版社改为「人民邮电出版社」，点击「提交修改」。
- **页面结果**：页面重定向至首页，对应图书的价格和出版社字段已更新为修改后的值。
- **数据库结果**：执行`SELECT * FROM book WHERE id = {目标ID};`，`price`字段为69.9，`publisher`字段为「人民邮电出版社」，修改操作生效。
- **截图说明**：
    - 截图7：修改页面填写修改内容的状态；
    - 截图8：首页展示修改后图书数据的列表；
    - 截图9：MySQL客户端查询修改后数据的结果。

### 3.4 删除图书测试
- **页面操作**：点击某图书的「删除」按钮，弹出「确定要删除这本图书吗？」确认框，点击「确定」。
- **页面结果**：页面重定向至首页，该图书从列表中消失，剩余图书数据展示正常。
- **数据库结果**：执行`SELECT * FROM book WHERE id = {删除ID};`，无查询结果，数据已从表中删除。
- **截图说明**：
    - 截图10：删除前首页的图书列表；
    - 截图11：删除确认弹窗；
    - 截图12：删除后首页的图书列表；
    - 截图13：MySQL客户端查询无删除ID数据的结果。

## 四、遇到的问题及解决方法
### 问题1：数据库连接失败，控制台报`Access denied for user 'root'@'localhost'`
- **原因**：`application.yml`中MySQL用户名/密码配置错误，或MySQL 9.6.0默认认证插件与JDBC驱动不兼容。
- **解决方法**：
    1. 核对`application.yml`中`spring.datasource.username`和`password`为本地MySQL的正确账号密码；
    2. 登录MySQL执行以下语句适配认证方式：
       ```sql
       ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '你的MySQL密码';
       FLUSH PRIVILEGES;
       ```

### 问题2：前端控制台报`Cannot read properties of null (reading 'length')`
- **原因**：Controller未将`bookList`放入Model，或Service层返回`null`，导致前端JS读取`bookList.length`时报错。
- **解决方法**：
    1. 在Controller首页方法中添加`model.addAttribute("bookList", bookService.findAllBooks());`，确保传递图书列表；
    2. 改造Service层`findAllBooks()`方法，兜底返回空列表：
       ```java
       public List<Book> findAllBooks() {
           List<Book> books = bookRepository.findAll();
           return books == null ? List.of() : books;
       }
       ```
    3. 前端JS中兜底赋值：`const bookList = /*[[${bookList}]]*/ [];`。

### 问题3：修改图书后，数据库新增一条数据而非更新原有数据
- **原因**：修改页面的表单未携带`id`字段，JPA的`save()`方法将无`id`的对象识别为新增操作。
- **解决方法**：在`update.html`表单中添加隐藏的`id`输入框，确保提交时携带图书ID：
  ```html
  <input type="hidden" name="id" th:value="${book.id}">
  ```

### 问题4：Thymeleaf修改页面数据无法回显，输入框为空
- **原因**：Thymeleaf表达式语法错误，或Controller未将`book`对象放入Model。
- **解决方法**：
    1. 检查表达式格式，确保字段名与实体类一致（如`th:value="${book.title}"`）；
    2. 在Controller的`toUpdate`方法中添加`model.addAttribute("book", bookService.findBookById(id));`，确保传递待修改的图书对象。

### 问题5：图片地址输入后，页面显示文本但图片无法加载
- **原因**：填写的图片地址为模拟地址（非真实可访问地址），属于正常现象。
- **解决方法**：实验核心是验证CRUD逻辑和数据绑定，无需处理图片加载问题，只需确保`imgUrl`字段能正常存入数据库、页面回显即可。

## 五、项目运行说明
1. 启动前确保MySQL服务已启动，且`book_db`数据库已创建；
2. 修改`application.yml`中的`spring.datasource.username`和`spring.datasource.password`为本地MySQL的账号密码；
3. 运行SpringBoot主类`JpaBookCrudApplication`，控制台无报错即启动成功；
4. 访问`http://localhost:8080/`，可完整完成新增、查询、修改、删除所有CRUD操作，页面交互正常，数据库数据与页面展示一致。