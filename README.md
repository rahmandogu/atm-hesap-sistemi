# atm-hesap-sistemi

Birden fazla hesapla çalışan, CSV dosya tabanlı Java ATM uygulaması.

Hesap bilgileri `hesaplar.csv`, yapılan işlemler `islemler.csv` dosyasında tutuluyor. İlk çalıştırmada örnek hesaplar otomatik oluşur:
- `1001` / PIN `1234`
- `1002` / PIN `2468`
- `1003` / PIN `1357`

Uygulamada bakiye sorgulama, para yatırma, para çekme, başka hesaba havale, ekstre görüntüleme ve PIN değiştirme var. Para çekmede 10 TL katı ve 15.000 TL günlük limit kontrolü yapılıyor. PIN bilgileri SHA-256 ile hashlenip kaydediliyor; 3 kez yanlış PIN girilirse hesap bloke oluyor. Havale yapıldığında hem gönderen hem alıcı hesabın ekstresine kayıt düşülüyor.

```bash
javac -d out src/model/*.java src/io/*.java src/service/*.java src/Main.java
java -cp out Main
```

**EN:** Multi-account Java ATM console app backed by CSV files (`hesaplar.csv`, `islemler.csv`). Supports balance check, deposits, withdrawals (10 TL multiples, 15,000 TL daily limit), transfers with logs on both accounts, PIN changes, SHA-256 PIN hashing, and account lockout after 3 wrong attempts.
