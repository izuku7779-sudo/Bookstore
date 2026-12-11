KUWENTO BOOKS - Bookstore POS + Online Reservation (Java Swing + SQLite)

HOW TO RUN (VS Code)
1. Keep your sqlite-jdbc jar inside the "lib" folder.
2. DELETE all old .java files in "src", then paste ALL the new ones from this zip.
3. Open src/Main.java and click Run (above main), or press F5.
   (Your existing bookstore_pos.db is upgraded automatically - nothing is lost.)

FLOW
  Landing page -> Sign in / Create account (customer sign up)

DEMO ACCOUNTS
  customer / customer123   (Juan Dela Cruz)  - browse, reserve, My Reservations
  cashier  / cashier123    (Ana Reyes)       - sell, handle reservations, sales history, low stock
  admin    / admin123      (Store Admin)     - everything + Reports, Manage Books, Staff Accounts

HOW RESERVATION WORKS (store pickup only, no delivery, no online payment)
  1. Customer signs up, picks books, chooses a pickup date and taps Reserve.
     The books are held (stock is deducted). The customer gets a RESERVATION SLIP:
     total + note "Please hand this slip to the cashier" (NOT an official receipt).
  2. Staff opens Reservations: Reserved -> Mark as ready.
  3. Customer comes to the store and hands the slip to the cashier.
     Cashier clicks "Process pickup & pay": picks customer type (Senior/PWD/Student discount),
     enters cash, and the OFFICIAL RECEIPT is generated. It counts in Sales History and Reports.
  4. Cancelling a reservation puts the books back in stock.

ACCOUNTS
  - Admin: Staff Accounts page -> rename a cashier, reset a password, add a new cashier,
    remove an account. Old receipts keep the name that was used at that time.
  - Customers cannot see Sales History, Low Stock, Reports, Manage Books or Staff Accounts.

OOP MAP
  Abstraction   : User (abstract), Book (abstract), Discount (abstract), BookDAO (interface), Page (interface)
  Encapsulation : private fields + getters/setters (Book, Sale, Reservation, CartItem, User ...)
  Inheritance   : Admin / Cashier / Customer extend User
                  PrintedBook / EBook extend Book
                  NoDiscount / SeniorDiscount / PwdDiscount / StudentDiscount extend Discount
  Polymorphism  : isAdmin()/isCustomer() per account type, getFinalPrice() per book type,
                  getRate() per discount, onShow() per page
  Others        : Reservation + ReservationStatus (enum), Validator, Cart, DAOs (SaleDAO, ReservationDAO, UserDAO)

THEME: brown / cream / gold - edit colors at the top of Theme.java
