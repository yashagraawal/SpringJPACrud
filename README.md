# SpringJPACrud

Simple traditional Spring MVC + JPA CRUD sample for POC/reproducer use, packaged as a WAR for JBoss EAP 8.1.

## Tech Summary
- Spring MVC (XML config, no Spring Boot)
- JPA (`persistence.xml`) with manual transaction handling in service code
- JSP view for CRUD UI
- WAR deployment on JBoss EAP 8.1

## Main Files and Purpose
- `src/main/java/org/springjpacrud/Users.java`: JPA entity model for `users` table.
- `src/main/java/org/springjpacrud/UserService.java`: business logic + bean-managed transactions (`begin/commit/rollback`) using `EntityManager`.
- `src/main/java/org/springjpacrud/CrudController.java`: MVC controller for list/create/update/delete operations from JSP forms.
- `src/main/webapp/WEB-INF/views/index.jsp`: single UI page containing form + table + edit/delete actions.
- `src/main/webapp/WEB-INF/web.xml`: servlet bootstrap; registers `DispatcherServlet` and points to `dispatch-servlet.xml`.
- `src/main/webapp/WEB-INF/dispatch-servlet.xml`: Spring MVC config (annotation support, component scan, JSP view resolver).
- `src/main/resources/META-INF/persistence.xml`: JPA persistence unit config (PU name, transaction type, datasource, entity class).
- `src/main/webapp/WEB-INF/jboss-web.xml`: JBoss deployment descriptor with application context root.
- `pom.xml`: Maven build/dependencies; WAR packaging and Java 17 target.

## One-line Component Description (Key XML Components)

### `web.xml`
- `DispatcherServlet`: central Spring MVC front controller.
- `contextConfigLocation`: tells servlet where Spring MVC XML config is.
- `servlet-mapping "/"`: routes all requests through Spring MVC.

### `dispatch-servlet.xml`
- `mvc:annotation-driven`: enables `@Controller`, `@RequestMapping`, and data binding.
- `context:component-scan`: auto-detects controller/service beans in `org.springjpacrud`.
- `InternalResourceViewResolver`: resolves view name `index` to `/WEB-INF/views/index.jsp`.

### `persistence.xml`
- `persistence-unit springJpaCrudPU`: named JPA unit used by service.
- `transaction-type RESOURCE_LOCAL`: manual local transactions (bean-managed style).
- `non-jta-data-source`: JBoss datasource JNDI name used for DB connection.
- `class org.springjpacrud.Users`: registers the entity class in the PU.

### `jboss-web.xml`
- `context-root`: deploy URL base path for the app in JBoss.

## Changes Required on Another Machine
1. Install JDK 17 and build with Java 17 (`maven.compiler.release=17`).
2. Create/configure a JBoss datasource matching `java:jboss/datasources/MysqlDS` (or update it in `persistence.xml`).
3. Run the required DB DDL so the `users` table exists.
4. Optionally change app URL path in `jboss-web.xml` (`context-root`).
5. Build and deploy:
   - `mvn clean package`
   - deploy `target/SpringJPACrud.war` to JBoss EAP 8.1.

## Required DB Query (Setup SQL)
Use this MySQL query to create the table expected by `org.springjpacrud.Users`:

```sql
CREATE TABLE users (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    age INT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    location VARCHAR(255) NULL,
    PRIMARY KEY (id)
);
```

## Query Used by the App
The list screen in `UserService#getAll()` runs this JPQL query:

```jpql
select u from Users u order by u.id
```
