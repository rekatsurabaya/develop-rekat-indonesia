import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/config/env_config.dart';

void main() {
  group('EnvConfig', () {
    test('staging ditandai isStaging dan memakai baseUrl lokal', () {
      expect(EnvConfig.staging.isStaging, isTrue);
      expect(EnvConfig.staging.baseUrl, contains('10.0.2.2'));
    });

    test('production tidak dianggap staging', () {
      expect(EnvConfig.production.isStaging, isFalse);
      expect(EnvConfig.production.baseUrl, contains('rekat4indonesia.org'));
    });

    test('konstanta komunitas dan hotline konsisten', () {
      expect(EnvConfig.staging.communityId, EnvConfig.lprCommunityId);
      expect(EnvConfig.production.communityId, EnvConfig.lprCommunityId);
      expect(EnvConfig.staging.whatsappHotlineUrl, EnvConfig.hotlineUrl);
      expect(EnvConfig.staging.defaultLanguageId, 43);
    });
  });
}
