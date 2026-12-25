import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';
import 'package:lapor_tbc_flutter/core/network/api_client.dart';
import 'package:mocktail/mocktail.dart';

import 'helpers/fakes.dart';

void main() {
  late Dio dio;

  setUp(() {
    dio = MockDio();
    registerFallbackValues();
  });

  group('setAuthToken', () {
    test('menambah lalu menghapus header Authorization', () {
      final client = ApiClient(config: EnvConfig.staging, dio: dio);
      final options = BaseOptions();

      when(() => dio.options).thenReturn(options);

      client.setAuthToken('abc123');
      expect(client.authToken, 'abc123');
      expect(options.headers['Authorization'], 'Bearer abc123');
      expect(options.headers['auth-token'], 'abc123');

      client.setAuthToken(null);
      expect(client.authToken, isNull);
      expect(options.headers.containsKey('Authorization'), isFalse);
      expect(options.headers.containsKey('auth-token'), isFalse);
    });
  });

  group('post & get', () {
    test('post meneruskan path dan data ke dio', () async {
      final client = ApiClient(config: EnvConfig.staging, dio: dio);
      final response = Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: {'ok': true},
      );

      when(
        () => dio.post(any(), data: any(named: 'data')),
      ).thenAnswer((_) async => response);

      final res = await client.post('contoh/path', data: {'a': 1});
      expect(res.data, {'ok': true});
      verify(
        () => dio.post('contoh/path', data: {'a': 1}),
      ).called(1);
    });

    test('get mengirim queryParameters ke dio', () async {
      final client = ApiClient(config: EnvConfig.staging, dio: dio);
      final response = Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: [],
      );

      when(
        () => dio.get(any(), queryParameters: any(named: 'queryParameters')),
      ).thenAnswer((_) async => response);

      await client.get('daftar', queryParameters: {'page': 1});
      verify(
        () => dio.get('daftar', queryParameters: {'page': 1}),
      ).called(1);
    });

    test('post pada production mengenkripsi payload menjadi _r dengan header _1 dan _2', () async {
      final client = ApiClient(config: _prodWithPassphrase('test-secret'), dio: dio);
      final response = Response<dynamic>(
        requestOptions: RequestOptions(path: 'x'),
        data: {'status': 200},
      );

      when(
        () => dio.post(
          any(),
          data: any(named: 'data'),
          options: any(named: 'options'),
        ),
      ).thenAnswer((_) async => response);

      await client.post('user/userLogin', data: {'userName': 'budi'});

      final captured = verify(
        () => dio.post(
          'user/userLogin',
          data: captureAny(named: 'data'),
          options: captureAny(named: 'options'),
        ),
      ).captured;

      final body = captured[0] as Map<String, dynamic>;
      final opts = captured[1] as Options;
      expect(body.containsKey('_r'), isTrue);
      expect(body['_r'], isA<String>());
      expect(opts.headers?['_1'], isA<String>());
      expect(opts.headers?['_2'], isA<String>());
    });

    test('post pada production menolak mengirim plaintext saat passphrase kosong', () async {
      final client = ApiClient(config: _prodWithPassphrase(''), dio: dio);

      await expectLater(
        client.post('user/userLogin', data: {'userName': 'budi'}),
        throwsA(isA<StateError>()),
      );
      verifyNever(() => dio.post(any(), data: any(named: 'data')));
    });
  });
}

EnvConfig _prodWithPassphrase(String passphrase) => EnvConfig(
      env: AppEnvironment.production,
      baseUrl: EnvConfig.production.baseUrl,
      communityId: EnvConfig.lprCommunityId,
      defaultLanguageId: 43,
      whatsappHotlineUrl: EnvConfig.hotlineUrl,
      aesPassphrase: passphrase,
      encryptRequests: true,
    );
