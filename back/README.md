# Yoga App !

Backend de l'application Yoga App !.

## Configuration du back

    - name: back
    - port: 8080

## Pré-requis pour le bon fonctionnement du back :

    -> JDK 21
    -> Docker
    -> Docker Compose
    -> Maven 3.9.3 (https://archive.apache.org/dist/maven/maven-3/3.9.3/binaries/) ou plus

## Démarrage du back

Pour démarrer le back, il :

- démarrer Docker-Desktop sur votre poste de travail local.
- lancer une console, se placer à la racine du projet et exécuter la commande Maven :

```
mvn spring-boot:run
```

Cette commande va :

- initialiser le container Docker qui contient la base de données
- lancer l'application back et le connecter à la base de données précédemment créée

Les traces logs devraient ressemblées à ceci :

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v3.5.5)

[back] [           main] c.o.s.SpringBootSecurityJwtApplication   : Starting
```

Sur Docker-Desktop, vous devriez voir apparaître un container MySQL qui correspond au projet.

![1-docker-desktop](pictures/1-docker-desktop.png)

Vous pouvez vous connecter à la base de données et vérifier que la table `USERS` a été créée.
Pour cela, cliquez sur le lien `back_mysql` ce qui vous amènera sur la vue complète de la base de données.
Dans l'onglet `Exec`, il faut :

1. se connecter à la base de données. Tapez la commande ci-dessous

   ```
   mysql -u user_test -p
   ```

   L'invite de commande demandera le mot de passe. Il est : `test_password`.

2. Se connecter au schéma de base de données `test`. Dans l'invite de commande, tapez la commande ci-dessous :

   ```
   use test;
   ```

3. Copier le contenu du fichier `ressources/sql/insert_user.sql` et l'exécuter dans l'invite de commande :

   ```
   INSERT INTO users(first_name, last_name, admin, email, password) VALUES ('Admin', 'Admin', true, 'yoga@studio.com', '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq');
   ```

4. Vérifier le contenu de la table `users`.

   ```
   select * from users;
   ```

   Le résultat devrait afficher les données de l'utilisateur inséré précédemment.

   Ce script crée l'utilisateur admin par défaut :
   - login: yoga@studio.com
   - password: test!1234

La capture d'écran ci-dessous résume les étapes précédentes :

![2-docker-desktop-bdd](pictures/2-docker-desktop-bdd.png)

## Tests et rapport de couverture

```bash
# exécutez les tests
mvn test

# générer les rapports de test
mvn test jacoco:report

# Consulter les rapports de tests
open target/surefire-reports/

# consulter la couverture des test
open target/site/jacoco/index.html

```

- **Résultats des tests** — Maven Surefire écrit les rapports dans `back/target/surefire-reports/`.

## Ressources

### Javadoc

Depuis la racine du dépôt, avec le JDK 21, exécutez la commande suivante.

```bash
# code source principal
mvn javadoc:javadoc
# Classes de test
mvn javadoc:test-javadoc
# consulter la javadoc
open target/reports/apidocs/index.html
```

### Collection Postman

Importez la collection Postman

> postman/yoga.postman_collection.json

La documentation de Postman se trouve ici :

https://learning.postman.com/docs/getting-started/importing-and-exporting-data/#importing-data-into-postman

### Documentation OpenAPI

La spécification [`openapi.yaml`](openapi.yaml) décrit les opérations de l’API du back-end. Après le démarrage du back-end, ouvrez [Swagger UI](http://localhost:8080/swagger-ui.html) pour parcourir la documentation en français. La page Swagger UI et le [fichier OpenAPI](http://localhost:8080/openapi.yaml) sont accessibles sans authentification. Les opérations protégées de l’API nécessitent un jeton JWT.
