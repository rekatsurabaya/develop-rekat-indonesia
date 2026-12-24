# Backend — Java 21 / Spring Boot 3.3.4 (WAR)

REST API untuk dashboard dan aplikasi mobile Lapor TBC. Output berupa **WAR** yang dideploy ke Tomcat di `/home/duretech/service`.

---

## Prerequisites (server `sby-dual13`)

| Tool | Versi terpasang | Catatan |
| :--- | :--- | :--- |
| **Java** | OpenJDK **21.0.11** | Wajib 21 (Spring Boot 3.3.4) |
| **Maven** | **3.9.9** | `apt-get install -y maven` |
| **MongoDB** | **7.0.22** | auth aktif, `127.0.0.1:27017`, db `indonesiaimon_db` |
| **Redis** | **8.0.2** | `127.0.0.1:6379`, pakai password (lihat catatan di bawah) |
| **Tomcat** | 10.1.19 | instance `app.rekat4indonesia.org`, port 8092 |

---

## Konfigurasi

Konfigurasi produksi **tidak disimpan di repo**. File aktif ada di server:

```
/home/duretech/service/WEB-INF/classes/application.properties
```

Berisi `dure.secretKey` (AES), kredensial MongoDB, Twilio, SendGrid, M-Pesa, template email, dan seluruh path upload/download. Sebelum rebuild, **backup file ini** — nilai aslinya tidak ada di mana pun selain server.

Kunci penting:

| Properti | Fungsi |
| :--- | :--- |
| `dure.secretKey` | Passphrase AES. **Harus identik** dengan passphrase mobile (`src-mobile/src/encryption/AESUtil.js`) dan `REACT_APP_AES_PASSPHRASE` frontend. |
| `spring.data.mongodb.*` | Koneksi MongoDB (user `indonesiadbuser_app`) |
| `server.port` / `server.servlet.contextPath` | Di file aktif terisi `8081`; runtime Tomcat memakai context `/service` di port 8092 |

---

## Redis — status pemakaian belum dipastikan

Redis **sudah terpasang dan berjalan** (password-only, hanya listen di `127.0.0.1` + `::1`), **tetapi belum dipastikan kode backend benar-benar memakainya.**

- Password Redis disimpan di `/etc/redis/redis.conf` (`requirepass`). Catat di vault kredensial, jangan di repo.
- **TODO sebelum deploy:** cek apakah ada pemakaian Redis (mis. `RedisTemplate`, `spring-boot-starter-data-redis`, `spring.data.redis.*`). Hasil pemeriksaan ini menentukan apakah properti Redis perlu ditambahkan ke `application.properties` atau Redis cukup dibiarkan (tidak dipakai).

```bash
# Cek referensi Redis di source & runtime config
grep -rn "spring-boot-starter-data-redis\|RedisTemplate\|lettuce\|spring.data.redis" . --include=*.java --include=*.xml --include=*.properties
grep -i redis /home/duretech/service/WEB-INF/classes/application.properties
```

- Jika **dipakai** → tambahkan ke `application.properties`:
  ```properties
  spring.data.redis.host=127.0.0.1
  spring.data.redis.port=6379
  spring.data.redis.password=<password-redis>
  ```
- Jika **tidak dipakai** → aman, Redis boleh dimatikan (`systemctl disable --now redis-server`) atau dibiarkan idle.

> Tanpa password di properti Spring, Redis yang ber-`requirepass` akan gagal koneksi. Ini titik gagal umum saat deploy.

---

## Build

```bash
mvn -q clean package -DskipTests
ls -lh target/*.war
```

Verify tooling cepat:

```bash
java -version 2>&1 | head -1   # openjdk version "21..."
mvn -v 2>&1 | head -1          # Apache Maven 3.9.9
```

### Deploy (hati-hati, ada downtime)

1. Backup dulu: `cp -a /home/duretech/service/WEB-INF/classes/application.properties ~/app.properties.bak`
2. Stop Tomcat instance `app.rekat4indonesia.org`.
3. Ganti isi `/home/duretech/service` dengan hasil WAR yang di-extract, **pertahankan** `application.properties` hasil backup.
4. Start Tomcat, cek log `WEB-INF/log` / `logs`.
5. Cek `curl -I https://app.rekat4indonesia.org/service/v1.0/`.

---

## Larangan

- Jangan commit `application.properties` berisi secret atau `.war` berisi konfigurasi produksi.
- Jangan upgrade Node/tooling frontend sebagai bagian pekerjaan backend.
