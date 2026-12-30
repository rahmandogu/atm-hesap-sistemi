# atm-hesap-sistemi

Çoklu hesap destekli, dosya tabanlı Java ATM ve hesap yönetim uygulaması.

## Temel İşlevler
- Hesap bilgileri `hesaplar.csv`, yapılan işlemler ise `islemler.csv` dosyasında saklanır.
- PIN değerleri dosyada açık metin yerine `SHA-256` özeti olarak tutulur.
- Arka arkaya 3 kez hatalı PIN girildiğinde hesap bloke edilir ve bu durum dosyaya kaydedilir.
- Bakiye/limit sorgulama, para yatırma, para çekme (10 TL katları ve 15.000 TL günlük limit), başka hesaba havale, ekstre görüntüleme ve PIN değiştirme desteklenir.
- Havale işlemlerinde hem gönderen hem alıcı hesap için işlem kaydı oluşturulur.

İlk çalıştırmada test için 3 hazır hesap oluşturulur:
- `1001` (PIN: `1234`)
- `1002` (PIN: `2468`)
- `1003` (PIN: `1357`)

## Çalıştırma
```bash
javac -d out src/model/*.java src/io/*.java src/service/*.java src/Main.java
java -cp out Main
```

## English
File-backed Java ATM and multi-account console application. Stores accounts (`hesaplar.csv`) and transaction logs (`islemler.csv`), hashes PINs with SHA-256, locks accounts after 3 failed login attempts, enforces 10 TL multiples and a 15,000 TL daily withdrawal limit with `BigDecimal`, and records dual-entry logs for inter-account transfers.
