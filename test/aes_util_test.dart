import 'package:flutter_test/flutter_test.dart';
import 'package:lapor_tbc_flutter/core/network/aes_util.dart';

void main() {
  const aes = AesUtil();
  const passphrase = 'test-passphrase';

  test('generateRandomHex menghasilkan 32 karakter hex (16 byte)', () {
    final salt = aes.generateRandomHex();
    final iv = aes.generateRandomHex();
    expect(salt.length, 32);
    expect(iv.length, 32);
    expect(RegExp(r'^[0-9a-f]{32}$').hasMatch(salt), isTrue);
    expect(RegExp(r'^[0-9a-f]{32}$').hasMatch(iv), isTrue);
  });

  test('encrypt dan decrypt mengembalikan plaintext yang sama', () {
    final salt = aes.generateRandomHex();
    final iv = aes.generateRandomHex();
    const plain = '{"communityId":"abc","languageId":43}';

    final cipher = aes.encrypt(salt, iv, passphrase, plain);
    expect(cipher, isNot(plain));

    final decrypted = aes.decrypt(salt, iv, passphrase, cipher);
    expect(decrypted, plain);
  });
}
