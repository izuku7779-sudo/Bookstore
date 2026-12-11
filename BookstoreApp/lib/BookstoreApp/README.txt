KUWENTO BOOKS - Bookstore POS (Java Swing + SQLite)

HOW TO RUN (VS Code)
1. Keep your sqlite-jdbc jar inside the "lib" folder.
2. Delete ALL old .java files in "src", then paste the new ones from this zip.
3. Open src/Main.java and click Run (above main), or press F5.
   (Your old bookstore_pos.db is upgraded automatically - nothing is lost.)

LOGIN
  cashier / cashier123   (Ana Reyes - can sell and view sales history)
  admin   / admin123     (Store Admin - also Reports and Manage Items)

FEATURES
  Login with roles, product cards with photos, category tabs, search
  Cart with +/-/remove, discounts (Senior 20%, PWD 20%, Student 10%)
  Cash received with quick buttons and live change
  Receipt with Print and Save as .txt, stock deduction
  Sales History (view any past receipt), Daily Sales Report, Low Stock alert
  Manage Items (add/edit/delete, choose photo) - low-stock rows in red

OOP MAP
  Abstraction   : Book (abstract), Discount (abstract), BookDAO (interface)
  Encapsulation : private fields + getters/setters (Book, Sale, CartItem, User ...)
  Inheritance   : PrintedBook / EBook extend Book;
                  NoDiscount / SeniorDiscount / PwdDiscount / StudentDiscount extend Discount
  Polymorphism  : getFinalPrice() and getFormat() per book type; getRate() per discount type
  Others        : Cart, SaleDAO, UserDAO, Database (separate responsibilities)

THEME: brown / cream / gold - edit colors at the top of Theme.java
