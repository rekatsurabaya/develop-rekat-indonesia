# Rekat Indonesia (Lapor TBC Flutter)

Aplikasi mobile Flutter untuk pelaporan, informasi layanan, pemetaan fasilitas kesehatan, survei, dan forum komunitas terkait TBC.

## Prasyarat

- Flutter SDK (channel `stable`)
- Dart SDK `^3.14.0`

## Menjalankan Aplikasi

1. Instal dependensi:
   ```bash
   flutter pub get
   ```
2. Jalankan aplikasi (default menggunakan konfigurasi `EnvConfig.staging` di `lib/main.dart`):
   ```bash
   flutter run
   ```

## Konfigurasi Environment

Konfigurasi environment tersedia di `lib/core/config/env_config.dart`:

- `EnvConfig.staging`: mengarah ke server lokal `http://10.0.2.2:8092/service/v1.0/`
- `EnvConfig.production`: mengarah ke `https://app.rekat4indonesia.org/service/v1.0/`

## Pengujian & Analisis Statis

Jalankan analisis statis dan seluruh unit/widget test dengan:

```bash
flutter analyze
flutter test
```

## CI/CD (Codemagic)

Workflow `unit_tests` pada `codemagic.yaml` menjalankan:

1. `flutter pub get`
2. `flutter analyze`
3. `flutter test --machine --coverage > test-results/flutter.json`

## Struktur Proyek

```text
lib/
├── core/
│   ├── config/      # Konfigurasi environment (staging & production)
│   ├── data/        # Repository & seed loader
│   ├── network/     # API client (Dio)
│   ├── state/       # AppController & state aplikasi
│   ├── theme/       # Tema light & dark
│   └── widgets/     # Komponen UI bersama (shell, banner)
└── features/        # Fitur: auth, home, rights, information, nearme, forum, report, survey, notifications, profile, tools
test/
├── helpers/         # Fakes, fixtures, dan helper pump widget
└── widget/          # Widget test per halaman
```
