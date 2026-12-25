import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/data/lapor_repository.dart';
import 'package:lapor_tbc_flutter/core/network/api_client.dart';
import 'package:mocktail/mocktail.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'helpers/fakes.dart';
import 'helpers/fixtures.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late MockDio dio;
  late LaporRepository repo;

  setUp(() {
    SharedPreferences.setMockInitialValues({});
    dio = MockDio();
    registerFallbackValues();
    when(() => dio.options).thenReturn(BaseOptions());
    repo = LaporRepository(
      api: ApiClient(config: EnvConfig.staging, dio: dio),
    );
  });

  group('laporan lokal', () {
    test('fetchReports kosong saat belum ada data', () async {
      expect(await repo.fetchReports(), isEmpty);
    });

    test('submitReport menyimpan lalu fetchReports mengembalikan terbaru dulu',
        () async {
      await repo.submitReport(
        category: 'Hambatan Layanan',
        facilityName: 'Puskesmas A',
        region: 'Jakarta',
        description: 'pertama',
      );
      await repo.submitReport(
        category: 'Hambatan Layanan',
        facilityName: 'Puskesmas B',
        region: 'Bandung',
        description: 'kedua',
      );

      final reports = await repo.fetchReports();
      expect(reports.length, 2);
      expect(reports.first.facilityName, 'Puskesmas B');
      expect(reports.first.status, 'Open');
    });

    test('submitReport tetap menyimpan walau backend gagal', () async {
      when(
        () => dio.post(any(), data: any(named: 'data')),
      ).thenThrow(DioException(requestOptions: RequestOptions(path: 'x')));

      final item = await repo.submitReport(
        category: 'Kategori',
        facilityName: 'Fasilitas',
        region: 'Wilayah',
        description: 'deskripsi',
      );
      expect(item.facilityName, 'Fasilitas');
      expect((await repo.fetchReports()).length, 1);
    });
  });

  group('notifikasi', () {
    test('fetchNotifications kosong saat belum ada data', () async {
      expect(await repo.fetchNotifications(), isEmpty);
    });

    test('submitReport menambahkan notifikasi otomatis', () async {
      await repo.submitReport(
        category: 'Hambatan Layanan',
        facilityName: 'Puskesmas A',
        region: 'Jakarta',
        description: 'pertama',
      );

      final notifications = await repo.fetchNotifications();
      expect(notifications.length, 1);
      expect(notifications.first.title, 'Laporan terkirim');
      expect(notifications.first.read, isFalse);
    });

    test('addNotification lalu fetchNotifications mengembalikan terbaru dulu',
        () async {
      await repo.addNotification(title: 'Satu', body: 'a');
      await repo.addNotification(title: 'Dua', body: 'b');

      final notifications = await repo.fetchNotifications();
      expect(notifications.length, 2);
      expect(notifications.first.title, 'Dua');
    });

    test('markNotificationRead menandai item tertentu sebagai terbaca',
        () async {
      await repo.addNotification(title: 'Satu', body: 'a');
      final id = (await repo.fetchNotifications()).first.id;

      await repo.markNotificationRead(id);

      final notifications = await repo.fetchNotifications();
      expect(notifications.single.read, isTrue);
    });
  });

  group('sesi', () {
    test('getSession null saat kosong', () async {
      expect(await repo.getSession(), isNull);
    });

    test('saveSession lalu getSession dan clearSession', () async {
      await repo.saveSession(username: 'budi', role: 'user');
      final session = await repo.getSession();
      expect(session?['username'], 'budi');
      expect(session?['role'], 'user');

      await repo.clearSession();
      expect(await repo.getSession(), isNull);
    });
  });

  group('fetchFacilities (staging / seed)', () {
    test('mengembalikan semua fasilitas tanpa filter', () async {
      final all = await repo.fetchFacilities();
      expect(all.length, 553);
    });

    test('memfilter berdasarkan region (case-insensitive)', () async {
      final all = await repo.fetchFacilities();
      final region = all.first.region;

      final filtered = await repo.fetchFacilities(region: region.toUpperCase());
      expect(filtered, isNotEmpty);
      for (final f in filtered) {
        expect(f.region.toLowerCase(), region.toLowerCase());
      }
    });

    test('FacilityItem.fromJson memakai default saat field hilang', () {
      final item = FacilityItem.fromJson({});
      expect(item.id, 0);
      expect(item.name, '-');
      expect(item.region, '-');
    });
  });

  group('model', () {
    test('ReportItem round-trip toJson/fromJson', () {
      final original = sampleReport(imagePath: '/tmp/a.png');
      final restored = ReportItem.fromJson(jsonDecode(jsonEncode(original.toJson())));
      expect(restored.id, original.id);
      expect(restored.imagePath, '/tmp/a.png');
    });

    test('CmsNode.plainDescription membersihkan HTML', () {
      final node = CmsNode.fromJson({
        'contentId': 1,
        'contentName': 'Judul',
        'contentList': [
          {'description': '<p>Halo<br/>Dunia &amp; semua</p>'},
        ],
        'childs': [],
      });
      expect(node.plainDescription, contains('Halo'));
      expect(node.plainDescription, contains('Dunia & semua'));
      expect(node.plainDescription, isNot(contains('<p>')));
    });

    test('sampleFacility membangun model valid', () {
      final f = sampleFacility(region: 'Bogor');
      expect(f.region, 'Bogor');
    });
  });

  group('cabang API produksi', () {
    late LaporRepository prod;

    setUp(() {
      prod = LaporRepository(
        api: ApiClient(config: EnvConfig.production, dio: dio),
      );
    });

    Response<dynamic> ok(dynamic data) => Response<dynamic>(
          requestOptions: RequestOptions(path: 'x'),
          data: {'status': 200, 'data': data},
        );

    void stubPost(Response<dynamic> response) {
      when(
        () => dio.post(
          any(),
          data: any(named: 'data'),
          options: any(named: 'options'),
        ),
      ).thenAnswer((_) async => response);
    }

    void stubPostThrow() {
      when(
        () => dio.post(
          any(),
          data: any(named: 'data'),
          options: any(named: 'options'),
        ),
      ).thenThrow(DioException(requestOptions: RequestOptions(path: 'x')));
    }

    test('fetchRegions memakai respons API saat sukses', () async {
      stubPost(ok(['Aceh', 'Bali']));
      expect(await prod.fetchRegions(), ['Aceh', 'Bali']);
    });

    test('fetchRegions fallback ke seed saat status bukan 200', () async {
      stubPost(Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: {'status': 500},
      ));
      expect(await prod.fetchRegions(), isNotEmpty);
    });

    test('fetchRegions fallback ke seed saat request gagal', () async {
      stubPostThrow();
      expect(await prod.fetchRegions(), isNotEmpty);
    });

    test('fetchFacilities memakai respons API saat sukses', () async {
      stubPost(ok([
        {
          'id': 7,
          'name': 'RS API',
          'region': 'Bali',
          'district': 'Denpasar',
          'latitude': '-8.6',
          'longitude': '115.2',
          'type': 'hospital',
        },
      ]));
      final list = await prod.fetchFacilities(region: 'Bali');
      expect(list.single.name, 'RS API');
      expect(list.single.typeIcon, 'hospital');
    });

    test('fetchFacilities fallback ke seed saat gagal', () async {
      stubPostThrow();
      expect(await prod.fetchFacilities(), isNotEmpty);
    });

    test('fetchRightsContent memakai respons API saat sukses', () async {
      stubPost(ok({
        'contentId': 28,
        'contentName': 'Hak',
        'contentList': [
          {'description': '<p>Isi hak</p>'},
        ],
        'childs': [],
      }));
      final node = await prod.fetchRightsContent(languageId: 1);
      expect(node?.contentName, 'Hak');
    });

    test('fetchRightsContent fallback seed bahasa Indonesia', () async {
      stubPostThrow();
      final node = await prod.fetchRightsContent(languageId: 43);
      expect(node, isNotNull);
    });

    test('fetchRightsContent fallback seed bahasa asing', () async {
      stubPostThrow();
      final node = await prod.fetchRightsContent(languageId: 2);
      expect(node, isNotNull);
    });

    test('fetchInfoContent memakai respons API saat sukses', () async {
      stubPost(ok({
        'contentId': 51,
        'contentName': 'Info',
        'contentList': [
          {'description': '<p>Isi info</p>'},
        ],
        'childs': [],
      }));
      final node = await prod.fetchInfoContent(languageId: 1);
      expect(node?.contentName, 'Info');
    });

    test('fetchInfoContent fallback seed bahasa Indonesia', () async {
      stubPostThrow();
      final node = await prod.fetchInfoContent(languageId: 43);
      expect(node, isNotNull);
    });

    test('fetchInfoContent fallback seed bahasa asing', () async {
      stubPostThrow();
      final node = await prod.fetchInfoContent(languageId: 2);
      expect(node, isNotNull);
    });
  });
}
