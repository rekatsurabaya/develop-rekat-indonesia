import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

import 'package:pointycastle/export.dart';

/// AES-256-CBC + PBKDF2-HMAC-SHA1 utility compatible with
/// `src-backend`'s `AesUtil.java` and `src-mobile`'s `AESUtil.js`.
class AesUtil {
  final int keySize;
  final int iterationCount;

  const AesUtil({this.keySize = 256, this.iterationCount = 1000});

  String generateRandomHex([int byteLength = 16]) {
    final rng = Random.secure();
    final bytes = List<int>.generate(byteLength, (_) => rng.nextInt(256));
    return _bytesToHex(bytes);
  }

  Uint8List generateKey(String saltHex, String passphrase) {
    final derivator = PBKDF2KeyDerivator(HMac(SHA1Digest(), 64));
    derivator.init(
      Pbkdf2Parameters(_hexToBytes(saltHex), iterationCount, keySize ~/ 8),
    );
    return derivator.process(Uint8List.fromList(utf8.encode(passphrase)));
  }

  String encrypt(
    String saltHex,
    String ivHex,
    String passphrase,
    String plainText,
  ) {
    final key = generateKey(saltHex, passphrase);
    final iv = _hexToBytes(ivHex);
    final cipher = PaddedBlockCipherImpl(
      PKCS7Padding(),
      CBCBlockCipher(AESEngine()),
    );
    cipher.init(
      true,
      PaddedBlockCipherParameters(
        ParametersWithIV(KeyParameter(key), iv),
        null,
      ),
    );
    final encrypted = cipher.process(Uint8List.fromList(utf8.encode(plainText)));
    return base64Encode(encrypted);
  }

  String decrypt(
    String saltHex,
    String ivHex,
    String passphrase,
    String cipherTextBase64,
  ) {
    final key = generateKey(saltHex, passphrase);
    final iv = _hexToBytes(ivHex);
    final cipher = PaddedBlockCipherImpl(
      PKCS7Padding(),
      CBCBlockCipher(AESEngine()),
    );
    cipher.init(
      false,
      PaddedBlockCipherParameters(
        ParametersWithIV(KeyParameter(key), iv),
        null,
      ),
    );
    final decrypted = cipher.process(base64Decode(cipherTextBase64));
    return utf8.decode(decrypted);
  }

  static Uint8List _hexToBytes(String hex) {
    final clean = hex.trim();
    final result = Uint8List(clean.length ~/ 2);
    for (var i = 0; i < result.length; i++) {
      result[i] = int.parse(clean.substring(i * 2, i * 2 + 2), radix: 16);
    }
    return result;
  }

  static String _bytesToHex(List<int> bytes) {
    final sb = StringBuffer();
    for (final b in bytes) {
      sb.write(b.toRadixString(16).padLeft(2, '0'));
    }
    return sb.toString();
  }
}
