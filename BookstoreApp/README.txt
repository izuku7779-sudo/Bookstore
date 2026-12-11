KUWENTO BOOKS - Java Swing + SQLite

RUN FROM THE PROJECT ROOT
1. Make sure a JDK is installed.
2. Compile the Java sources:
   javac -d out lib\BookstoreApp\lib\*.java
3. Run the application:
   java -cp "out;lib\sqlite-jdbc-3.54.1.0.jar" Main

The app opens the welcome page. Sign in with one of these demo accounts:
  customer / customer123
  cashier  / cashier123
  admin    / admin123

The local database is bookstore_pos.db. Existing databases are upgraded
automatically when the app starts.
