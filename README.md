# 🎧 Spotify Clone — JavaFX

Spotify-ს მსგავსი მუსიკის პლეიერი JavaFX-ით. სიმღერები stream-ირდება პირდაპირ ინტერნეტიდან,
ლოკალური mp3 ფაილების გარეშე. მომხმარებლების/ლაიქების/skip-ების მონაცემები SQLite ბაზაში ინახება.

## ✨ ფუნქციონალი

| ფუნქცია | აღწერა |
|---|---|
| 🔐 Login / Register | BCrypt-ით ჰეშირებული პაროლები, username ან email-ით შესვლა |
| ▶ Play / Pause / Skip | სიმღერების stream-ური დაკვრა ინტერნეტიდან (MediaPlayer) |
| ⏮⏭ Previous / Next | queue-ში ნავიგაცია |
| ❤ Like / Unlike | ლაიქების შენახვა SQLite ბაზაში, ცალკე "მოწონებული" სია |
| ⭐ Premium | Premium-ის შეძენა (demo) — skip ლიმიტი მოიხსნება |
| 🚫 Skip ლიმიტი | უფასო: max 4 skip / საათში (rolling window), Premium: ∞ |
| 🔊 Volume Slider | ხმის სიძლიერის კონტროლი |
| ⏱ Progress Bar | ტრეკის პროგრესი + seek (დაჭერით გადახტომა) |
| 🚪 Logout | სესიის გასუფთავება + მუსიკის შეჩერება |

## 📋 მოთხოვნები

- **Java 17+** (Java 21 გამოიყენება)
- **Maven 3.6+**
- ინტერნეტ კავშირი (სიმღერები ინტერნეტიდან უკრავს)

## 🚀 გაშვება

### ვარიანტი 1 — Maven-ით (რეკომენდებული)

```bash
# პროექტის გახსნა
cd spotify-clone

# გაშვება (ჩამოტვირთვა + კომპილაცია + გაშვება)
mvn clean javafx:run
```

### ვარიანტი 2 — IDE-ით (IntelliJ IDEA / Eclipse)

1. `File → Open` → `spotify-clone` დირექტორია (Maven პროექტი)
2. Maven-ი ავტომატურად ჩამოტვირთავს dependency-ებს
3. `MainApp.java`-ზე მაუსის მარჯვენა ღილაკი → `Run 'MainApp.main()'`

### ვარიანტი 3 — Fat JAR-ად

```bash
mvn clean package
java -jar target/spotify-clone-1.0.0.jar
```
> ⚠️ Fat JAR-ად გაშვება შეიძლება მოითხოვდეს `--module-path`-ის მითითებას JavaFX SDK-სთვის.

## 🗂 პროექტის სტრუქტურა

```
src/main/java/com/spotifyclone/
├── MainApp.java                    ← შესასვლელი წერტილი
├── model/
│   ├── User.java                   ← მომხმარებლის მოდელი
│   └── Song.java                   ← სიმღერის მოდელი (JavaFX properties)
├── dao/
│   ├── UserDAO.java                ← users ცხრილის CRUD
│   ├── SongDAO.java                ← songs + likes ცხრილის CRUD
│   └── SkipEventDAO.java           ← skip_events ცხრილი (rolling window)
├── service/
│   ├── AuthService.java            ← რეგისტრაცია/ლოგინი/ვალიდაცია
│   ├── MusicPlayerService.java     ← JavaFX MediaPlayer wrapper
│   └── PremiumService.java         ← skip ლიმიტი + premium შეძენა
├── controller/
│   ├── LoginController.java
│   ├── RegisterController.java
│   ├── MainController.java         ← მთავარი ეკრანი (player + სიმღერები)
│   ├── PremiumController.java
│   └── SongRowCell.java            ← ListView custom cell
└── util/
    ├── DatabaseManager.java        ← SQLite კავშირი + ცხრილების შექმნა
    ├── DataSeeder.java             ← სიმღერების საწყისი მონაცემები
    ├── PasswordUtil.java           ← BCrypt hash/verify
    ├── SessionManager.java         ← ავტორიზებული მომხმარებლის სესია
    ├── PlayerContext.java          ← Services Singleton (ეკრანებს შორის)
    └── ViewManager.java            ← FXML ეკრანებს შორის ნავიგაცია

src/main/resources/com/spotifyclone/
├── fxml/
│   ├── login.fxml
│   ├── register.fxml
│   ├── main.fxml
│   ├── premium.fxml
│   └── song_cell.fxml
└── css/
    └── style.css                   ← Spotify dark theme
```

## 🎵 მუსიკის წყარო

სიმღერები stream-ირდება **SoundHelix**-იდან (`www.soundhelix.com`) —
ეს არის საჯარო, პირდაპირი (direct) mp3 URL-ები, რომლებსაც JavaFX-ის
`MediaPlayer` პირდაპირ ინტერნეტიდან უკრავს ლოკალური ფაილების ჩამოტვირთვის გარეშე.
Cover სურათები მოდის `picsum.photos`-დან (random placeholder სურათები).

## 🗃 ბაზის ფაილი

SQLite ბაზა (`spotifyclone.db`) ინახება `~/.spotifyclone/` დირექტორიაში,
რომ ხელახლა build-ისა და განახლებებისას მომხმარებლების მონაცემები არ დაიკარგოს.

## 🔒 Skip ლოგიკა

- **უფასო**: max 4 skip ბოლო 1 საათში (rolling window — არა გაყინული 1-საათიანი ციკლი)
- **Premium**: შეუზღუდავი skip
- Premium-ის "შეძენა" სიმულირებულია (demo) — რეალური გადახდა არ ხდება
