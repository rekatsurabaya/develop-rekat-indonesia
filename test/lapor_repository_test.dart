import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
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
    FlutterSecureStorage.setMockInitialValues({});
    dio = MockDio();
    registerFallbackValues();
    when(() => dio.options).thenReturn(BaseOptions());
    repo = LaporRepository(
      api: ApiClient(config: EnvConfig.staging, dio: dio),
    );
  });

  const service = ServiceItem(id: 7, name: 'Hambatan Layanan');
  const questions = [
    ServiceQuestion(
      id: 11,
      title: 'Faskes',
      question: 'Nama faskes',
      type: 'text',
      options: {},
      isMandatory: true,
      sequenceId: 1,
    ),
  ];
  const responses = {
    11: ['Puskesmas A'],
  };

  Future<ReportItem> submit() => repo.submitReport(
        service: service,
        questions: questions,
        responses: responses,
      );

  Response<dynamic> okResponse() => Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: {'status': 200},
      );

  group('laporan lokal', () {
    test('fetchReports kosong saat belum ada data', () async {
      expect(await repo.fetchReports(), isEmpty);
    });

    test('submitReport menyimpan lalu fetchReports mengembalikan terbaru dulu',
        () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      await submit();
      await repo.submitReport(
        service: const ServiceItem(id: 8, name: 'Stigma'),
        questions: questions,
        responses: const {
          11: ['Puskesmas B'],
        },
      );

      final reports = await repo.fetchReports();
      expect(reports.length, 2);
      expect(reports.first.category, 'Stigma');
      expect(reports.first.description, 'Puskesmas B');
      expect(reports.first.status, 'Open');
    });

    test('submitReport menolak kirim ke server tanpa login (pendingSync)', () async {
      final item = await submit();
      expect(item.syncStatus, SyncStatus.pendingSync);
      verifyNever(() => dio.post(any(), data: any(named: 'data')));
      expect((await repo.fetchReports()).length, 1);
    });

    test('submitReport tetap menyimpan walau backend gagal', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenThrow(DioException(requestOptions: RequestOptions(path: 'x')));

      final item = await submit();
      expect(item.syncStatus, SyncStatus.pendingSync);
      expect((await repo.fetchReports()).length, 1);
    });

    test('submitReport mengirim payload addCaseForService sesuai kontrak backend', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenAnswer((_) async => okResponse());

      final item = await submit();
      expect(item.syncStatus, SyncStatus.synced);

      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data')),
      ).captured;
      expect(captured[0], 'caseSetForService/addCaseForService');
      final body = captured[1] as Map<String, dynamic>;
      expect(body['userId'], 5);
      expect(body['serviceId'], 7);
      expect(body['communityId'], EnvConfig.staging.communityId);
      final qr = (body['questionResponse'] as List).single as Map<String, dynamic>;
      expect(qr['serviceQuestionId'], 11);
      expect(qr['response'], {'value': ['Puskesmas A']});
    });

    test('submitReport berstatus pendingSync saat backend membalas non-200', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data'))).thenAnswer(
        (_) async => Response<dynamic>(
          requestOptions: RequestOptions(path: 'x'),
          data: {'status': 500},
        ),
      );
      expect((await submit()).syncStatus, SyncStatus.pendingSync);
    });

    test('retryPendingReports mengirim ulang laporan tertunda hingga synced', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenThrow(DioException(requestOptions: RequestOptions(path: 'x')));
      await submit();
      expect((await repo.fetchReports()).single.syncStatus, SyncStatus.pendingSync);

      when(() => dio.post(any(), data: any(named: 'data')))
          .thenAnswer((_) async => okResponse());
      await repo.retryPendingReports();

      expect((await repo.fetchReports()).single.syncStatus, SyncStatus.synced);
    });
  });

  group('survei', () {
    const survey = SurveyItem(id: 3, name: 'Survei Uji');
    const sections = [
      SurveySectionData(id: 30, name: 'B1', questions: [
        ServiceQuestion(
          id: 300,
          title: 'T',
          question: 'Pertanyaan',
          type: 'text',
          options: {},
          isMandatory: false,
          sequenceId: 1,
        ),
      ]),
    ];
    const answers = {
      300: ['jawab'],
    };

    test('submitSurvey mengirim kontrak addCaseSetForSurvey yang valid', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenAnswer((_) async => okResponse());

      final sent = await repo.submitSurvey(survey: survey, sections: sections, responses: answers);
      expect(sent, isTrue);

      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data')),
      ).captured;
      expect(captured[0], 'caseSetSurvey/addCaseSetForSurvey');
      final body = captured[1] as Map<String, dynamic>;
      expect(body['userId'], 5);
      expect(body['surveyId'], 3);
      expect(body['sectionId'], 30);
      final qr = (body['questionResponse'] as List).single as Map<String, dynamic>;
      expect(qr['surveySectionQuestionId'], 300);
      expect(qr['response'], {'value': ['jawab']});
      expect(await repo.pendingSurveyCount(), 0);
    });

    test('submitSurvey tanpa login masuk antrean dan tidak memanggil server', () async {
      final sent = await repo.submitSurvey(survey: survey, sections: sections, responses: answers);
      expect(sent, isFalse);
      expect(await repo.pendingSurveyCount(), 1);
      verifyNever(() => dio.post(any(), data: any(named: 'data')));
    });

    test('retryPendingReports mengirim ulang survei yang tertunda', () async {
      await repo.submitSurvey(survey: survey, sections: sections, responses: answers);
      expect(await repo.pendingSurveyCount(), 1);

      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenAnswer((_) async => okResponse());
      await repo.retryPendingReports();

      expect(await repo.pendingSurveyCount(), 0);
    });

    test('survei multi-bagian memakai endpoint MultipleSections', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenAnswer((_) async => okResponse());
      final two = [
        sections.first,
        const SurveySectionData(id: 31, name: 'B2', questions: []),
      ];

      await repo.submitSurvey(survey: survey, sections: two, responses: answers);

      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data')),
      ).captured;
      expect(captured[0], 'caseSetSurvey/addCaseSetForSurveyWithMultipleSections');
      expect((captured[1] as Map)['sectionId'], [30, 31]);
    });
  });

  group('akun (registrasi dan kata sandi)', () {
    late LaporRepository prod;

    DioException httpError(int code) => DioException(
          requestOptions: RequestOptions(path: 'x'),
          response: Response<dynamic>(
            requestOptions: RequestOptions(path: 'x'),
            statusCode: code,
            data: {'message': 'x'},
          ),
          type: DioExceptionType.badResponse,
        );

    setUp(() {
      prod = LaporRepository(
        api: ApiClient(
          config: EnvConfig(
        env: AppEnvironment.production,
        baseUrl: EnvConfig.production.baseUrl,
        communityId: EnvConfig.lprCommunityId,
        defaultLanguageId: 43,
        whatsappHotlineUrl: EnvConfig.hotlineUrl,
        aesPassphrase: 'test-secret',
        encryptRequests: true,
      ),
          dio: dio,
        ),
      );
    });

    test('registerApplicant mengirim kontrak addApplicant dan menyimpan sesi', () async {
      when(() => dio.post(any(), data: any(named: 'data', that: isNotNull),
              options: any(named: 'options')))
          .thenAnswer((_) async => Response<dynamic>(
                requestOptions: RequestOptions(path: 'x'),
                data: {
                  'status': 200,
                  'data': {'userId': 77, 'roleType': 'Applicant', 'userName': 'budi'},
                },
              ));

      final error = await prod.registerApplicant(nickName: 'budi');

      expect(error, isNull);
      final session = await prod.getSession();
      expect(session?['userId'], '77');
      expect(session?['role'], 'Applicant');
      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data'), options: captureAny(named: 'options')),
      ).captured;
      expect(captured[0], 'user/addApplicant');
    });

    test('registerApplicant memulihkan akun lewat checkIfApplicantExists saat duplikat', () async {
      var call = 0;
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenAnswer((_) async {
        call++;
        if (call == 1) throw httpError(400);
        return Response<dynamic>(
          requestOptions: RequestOptions(path: 'x'),
          data: {
            'status': 200,
            'data': {'userId': 55, 'roleType': 'Applicant'},
          },
        );
      });

      final error = await prod.registerApplicant(nickName: 'budi');

      expect(error, isNull);
      expect((await prod.getSession())?['userId'], '55');
    });

    test('registerApplicant gagal jaringan mengembalikan pesan dan tidak membuat sesi', () async {
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenThrow(DioException(requestOptions: RequestOptions(path: 'x')));

      final error = await prod.registerApplicant(nickName: 'budi');

      expect(error, contains('Pendaftaran gagal'));
      expect(await prod.getSession(), isNull);
    });

    test('updateProfile tanpa login ditolak dengan pesan dan tidak memanggil server', () async {
      final error = await prod.updateProfile(nickName: 'budi');
      expect(error, contains('Masuk atau daftar'));
      verifyNever(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')));
    });

    test('updateProfile mengirim kontrak updateUserProfile dan memperbarui sesi', () async {
      await prod.saveSession(username: 'lama', role: 'Applicant', userId: '9');
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenAnswer((_) async => Response<dynamic>(
                requestOptions: RequestOptions(path: 'x'),
                data: {'status': 200},
              ));

      final error = await prod.updateProfile(nickName: 'baru', age: '18 - 25 tahun');

      expect(error, isNull);
      expect((await prod.getSession())?['username'], 'baru');
      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data'), options: captureAny(named: 'options')),
      ).captured;
      expect(captured[0], 'user/updateUserProfile');
    });

    test('setContentLike tanpa login ditolak tanpa memanggil server', () async {
      final error = await prod.setContentLike(
        node: CmsNode(contentId: 1, contentName: 'A', descriptionHtml: '', childs: const []),
        like: true,
      );
      expect(error, contains('Masuk atau daftar'));
      verifyNever(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')));
    });

    test('setContentLike mengirim kontrak likeContent / unlikeContent', () async {
      await prod.saveSession(username: 'budi', role: 'Applicant', userId: '9');
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenAnswer((_) async => Response<dynamic>(
                requestOptions: RequestOptions(path: 'x'),
                data: {'status': 200},
              ));
      final node = CmsNode(contentId: 28, contentName: 'Hak', descriptionHtml: '', childs: const []);

      expect(await prod.setContentLike(node: node, like: true), isNull);
      expect(await prod.setContentLike(node: node, like: false), isNull);

      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data'), options: captureAny(named: 'options')),
      ).captured;
      expect(captured[0], 'cms/likeContent');
      expect(captured[3], 'cms/unlikeContent');
      // Produksi mengenkripsi payload: body hanya berisi `_r` dan kuncinya di header.
      expect((captured[1] as Map).keys, ['_r']);
      expect((captured[2] as dynamic).headers.keys, containsAll(['_1', '_2']));
    });

    test('addComment tanpa login / kosong ditolak tanpa memanggil server', () async {
      final node = CmsNode(contentId: 1, contentName: 'A', descriptionHtml: '', childs: const []);
      expect(await prod.addComment(node: node, comment: '   '), contains('tidak boleh kosong'));
      expect(await prod.addComment(node: node, comment: 'halo'), contains('Masuk atau daftar'));
      verifyNever(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')));
    });

    test('addComment mengirim kontrak addCommentToContent terenkripsi', () async {
      await prod.saveSession(username: 'budi', role: 'Applicant', userId: '9');
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenAnswer((_) async => Response<dynamic>(
                requestOptions: RequestOptions(path: 'x'),
                data: {'status': 200},
              ));
      final node = CmsNode(contentId: 28, contentName: 'Hak', descriptionHtml: '', childs: const []);
      expect(await prod.addComment(node: node, comment: ' halo '), isNull);
      final captured = verify(
        () => dio.post(captureAny(), data: captureAny(named: 'data'), options: captureAny(named: 'options')),
      ).captured;
      expect(captured[0], 'cms/addCommentToContent');
      expect((captured[1] as Map).keys, ['_r']);
    });

    test('fetchComments membaca daftar dan membuang komentar kosong', () async {
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenAnswer((_) async => Response<dynamic>(
                requestOptions: RequestOptions(path: 'x'),
                data: {
                  'status': 200,
                  'data': [
                    {'userId': 1, 'userName': 'Ani', 'comment': 'Terima kasih'},
                    {'userId': 2, 'userName': 'Bo', 'comment': '  '},
                  ],
                },
              ));
      final node = CmsNode(contentId: 28, contentName: 'Hak', descriptionHtml: '', childs: const []);
      final list = await prod.fetchComments(node);
      expect(list.map((c) => c.userName), ['Ani']);
    });

    test('fetchComments gagal jaringan -> daftar kosong', () async {
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenThrow(httpError(500));
      final node = CmsNode(contentId: 28, contentName: 'Hak', descriptionHtml: '', childs: const []);
      expect(await prod.fetchComments(node), isEmpty);
    });

    test('forgotPassword: 404 menjadi pesan pengguna tidak ditemukan', () async {
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenThrow(httpError(404));
      expect(await prod.forgotPassword('hantu'), 'Nama pengguna tidak ditemukan.');
    });

    test('forgotPassword sukses mengembalikan null', () async {
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenAnswer((_) async => Response<dynamic>(
                requestOptions: RequestOptions(path: 'x'),
                data: {'status': 200},
              ));
      expect(await prod.forgotPassword('budi'), isNull);
    });

    test('resetPassword: 400 menjadi pesan kata sandi lama salah/pernah dipakai', () async {
      when(() => dio.post(any(), data: any(named: 'data'), options: any(named: 'options')))
          .thenThrow(httpError(400));
      final error = await prod.resetPassword(
        userName: 'budi',
        oldPassword: 'a',
        newPassword: 'b',
      );
      expect(error, contains('Kata sandi lama salah'));
    });
  });

  group('notifikasi', () {
    test('fetchNotifications kosong saat belum ada data', () async {
      expect(await repo.fetchNotifications(), isEmpty);
    });

    test('submitReport menambahkan notifikasi otomatis', () async {
      await repo.saveSession(username: 'budi', role: 'user', userId: '5');
      when(() => dio.post(any(), data: any(named: 'data')))
          .thenAnswer((_) async => okResponse());
      await submit();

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

    test('token disimpan di secure storage, bukan di shared_preferences', () async {
      await repo.saveSession(username: 'budi', role: 'user', token: 'rahasia-123');

      final prefs = await SharedPreferences.getInstance();
      final raw = prefs.getString('lapor_tbc_user_session')!;
      expect(raw.contains('rahasia-123'), isFalse);

      final session = await repo.getSession();
      expect(session?['token'], 'rahasia-123');
      expect(repo.api.authToken, 'rahasia-123');

      await repo.clearSession();
      expect(await const FlutterSecureStorage().read(key: 'lapor_tbc_auth_token'), isNull);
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
        api: ApiClient(
          config: EnvConfig(
            env: AppEnvironment.production,
            baseUrl: EnvConfig.production.baseUrl,
            communityId: EnvConfig.lprCommunityId,
            defaultLanguageId: 43,
            whatsappHotlineUrl: EnvConfig.hotlineUrl,
            aesPassphrase: 'test-secret',
            encryptRequests: true,
          ),
          dio: dio,
        ),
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
