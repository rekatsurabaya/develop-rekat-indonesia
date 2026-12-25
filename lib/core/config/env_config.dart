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
    this.aesPassphrase = 'dure@techno',
    this.encryptRequests = false,
  });

  bool get isStaging => env == AppEnvironment.staging;

  static const String lprCommunityId = 'f0444753f024c3b7f7ca4c8de00a51cc';
  static const String hotlineUrl = 'https://wa.link/182zk0';
  static const String defaultPassphrase = String.fromEnvironment(
    'AES_PASSPHRASE',
    defaultValue: 'dure@techno',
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
}
