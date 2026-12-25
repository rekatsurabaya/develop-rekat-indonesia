enum AppEnvironment { staging, production }

class EnvConfig {
  final AppEnvironment env;
  final String baseUrl;
  final String communityId;
  final int defaultLanguageId;
  final String whatsappHotlineUrl;
  final String aesPassphrase;
  final bool encryptRequests;

  const EnvConfig({
    required this.env,
    required this.baseUrl,
    required this.communityId,
    required this.defaultLanguageId,
    required this.whatsappHotlineUrl,
    required this.aesPassphrase,
    this.encryptRequests = false,
  });

  bool get isStaging => env == AppEnvironment.staging;

  static const String lprCommunityId = 'f0444753f024c3b7f7ca4c8de00a51cc';
  static const String hotlineUrl = 'https://wa.link/182zk0';

  /// Must be supplied at build time via `--dart-define=AES_PASSPHRASE=...`.
  /// There is no production-safe default: an empty value here means the
  /// build pipeline forgot to inject the real secret, which must fail loudly
  /// instead of silently shipping a guessable key.
  static const String defaultPassphrase = String.fromEnvironment(
    'AES_PASSPHRASE',
  );

  /// Staging points to local isolated server (safe, never touches production DB).
  static const staging = EnvConfig(
    env: AppEnvironment.staging,
    baseUrl: 'http://10.0.2.2:8092/service/v1.0/',
    communityId: lprCommunityId,
    defaultLanguageId: 43,
    whatsappHotlineUrl: hotlineUrl,
    aesPassphrase: defaultPassphrase,
    encryptRequests: false,
  );

  /// Production points to the live organization server with AES payload encryption.
  static const production = EnvConfig(
    env: AppEnvironment.production,
    baseUrl: 'https://app.rekat4indonesia.org/service/v1.0/',
    communityId: lprCommunityId,
    defaultLanguageId: 43,
    whatsappHotlineUrl: hotlineUrl,
    aesPassphrase: defaultPassphrase,
    encryptRequests: true,
  );

  /// Returns [production] but throws if the build did not inject a real
  /// AES passphrase, so a misconfigured release build fails at startup
  /// instead of silently shipping with a guessable/empty key.
  static EnvConfig get productionChecked {
    if (defaultPassphrase.isEmpty) {
      throw StateError(
        'AES_PASSPHRASE was not provided at build time. '
        'Build with --dart-define=AES_PASSPHRASE=<secret> for production.',
      );
    }
    return production;
  }
}
