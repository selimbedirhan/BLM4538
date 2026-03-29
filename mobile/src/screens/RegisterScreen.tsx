/**
 * RegisterScreen — Kayıt Ekranı
 *
 * Yeni kullanıcıların hesap oluşturmasını sağlar.
 * Backend'teki POST /api/auth/register endpoint'ine istek gönderir.
 *
 * Alanlar:
 * - E-posta (zorunlu, @Email formatı)
 * - Kullanıcı Adı (zorunlu, 3-50 karakter)
 * - Şifre (zorunlu, min 8 karakter)
 * - Görünür Ad (opsiyonel)
 */

import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  StyleSheet,
  TouchableOpacity,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  ActivityIndicator,
  StatusBar,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { NativeStackNavigationProp } from '@react-navigation/native-stack';
import { useAuth } from '../context/AuthContext';

type RegisterScreenProps = {
  navigation: NativeStackNavigationProp<any>;
};

export default function RegisterScreen({ navigation }: RegisterScreenProps) {
  const { register } = useAuth();

  // ------------------------------------------------------------------
  //  Form state
  // ------------------------------------------------------------------
  const [email, setEmail] = useState('');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [showPassword, setShowPassword] = useState(false);

  // ------------------------------------------------------------------
  //  Kayıt İşlemi
  // ------------------------------------------------------------------
  const handleRegister = async () => {
    // Form doğrulama
    if (!email.trim()) {
      setError('E-posta adresini giriniz');
      return;
    }
    if (!username.trim()) {
      setError('Kullanıcı adını giriniz');
      return;
    }
    if (username.trim().length < 3) {
      setError('Kullanıcı adı en az 3 karakter olmalıdır');
      return;
    }
    if (!password.trim()) {
      setError('Şifrenizi giriniz');
      return;
    }
    if (password.length < 8) {
      setError('Şifre en az 8 karakter olmalıdır');
      return;
    }

    setError('');
    setIsLoading(true);

    try {
      await register({
        email: email.trim(),
        username: username.trim(),
        password,
        displayName: displayName.trim() || undefined,
      });
      // Başarılı kayıt → AuthContext güncellenir → Navigator otomatik Home'a yönlendirir
    } catch (err: any) {
      const errorMessage =
        err.response?.data?.message ||
        err.response?.data?.error ||
        'Kayıt başarısız. Lütfen bilgilerinizi kontrol edin.';
      setError(errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  const clearError = () => setError('');

  return (
    <LinearGradient
      colors={['#0f0c29', '#302b63', '#24243e']}
      style={styles.container}
    >
      <StatusBar barStyle="light-content" />
      <KeyboardAvoidingView
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.keyboardView}
      >
        <ScrollView
          contentContainerStyle={styles.scrollContent}
          keyboardShouldPersistTaps="handled"
          showsVerticalScrollIndicator={false}
        >
          {/* -------------------------------------------------------- */}
          {/*  Başlık                                                   */}
          {/* -------------------------------------------------------- */}
          <View style={styles.headerContainer}>
            <Text style={styles.headerTitle}>Hesap Oluştur ✨</Text>
            <Text style={styles.subtitle}>
              Odaklanma yolculuğuna başlamak için kaydolun
            </Text>
          </View>

          {/* -------------------------------------------------------- */}
          {/*  Form Kartı                                               */}
          {/* -------------------------------------------------------- */}
          <View style={styles.formCard}>
            {/* Hata Mesajı */}
            {error ? (
              <View style={styles.errorContainer}>
                <Text style={styles.errorIcon}>⚠️</Text>
                <Text style={styles.errorText}>{error}</Text>
              </View>
            ) : null}

            {/* E-posta */}
            <View style={styles.inputGroup}>
              <Text style={styles.inputLabel}>E-posta</Text>
              <View style={styles.inputContainer}>
                <Text style={styles.inputFieldIcon}>📧</Text>
                <TextInput
                  style={styles.input}
                  placeholder="ornek@email.com"
                  placeholderTextColor="rgba(255,255,255,0.3)"
                  value={email}
                  onChangeText={(text) => { setEmail(text); clearError(); }}
                  keyboardType="email-address"
                  autoCapitalize="none"
                  autoCorrect={false}
                />
              </View>
            </View>

            {/* Kullanıcı Adı */}
            <View style={styles.inputGroup}>
              <Text style={styles.inputLabel}>Kullanıcı Adı</Text>
              <View style={styles.inputContainer}>
                <Text style={styles.inputFieldIcon}>👤</Text>
                <TextInput
                  style={styles.input}
                  placeholder="kullanici_adi"
                  placeholderTextColor="rgba(255,255,255,0.3)"
                  value={username}
                  onChangeText={(text) => { setUsername(text); clearError(); }}
                  autoCapitalize="none"
                  autoCorrect={false}
                />
              </View>
            </View>

            {/* Görünür Ad (Opsiyonel) */}
            <View style={styles.inputGroup}>
              <Text style={styles.inputLabel}>
                Görünür Ad{' '}
                <Text style={styles.optionalBadge}>(opsiyonel)</Text>
              </Text>
              <View style={styles.inputContainer}>
                <Text style={styles.inputFieldIcon}>✏️</Text>
                <TextInput
                  style={styles.input}
                  placeholder="Selim Bedirhan"
                  placeholderTextColor="rgba(255,255,255,0.3)"
                  value={displayName}
                  onChangeText={(text) => { setDisplayName(text); clearError(); }}
                />
              </View>
            </View>

            {/* Şifre */}
            <View style={styles.inputGroup}>
              <Text style={styles.inputLabel}>Şifre</Text>
              <View style={styles.inputContainer}>
                <Text style={styles.inputFieldIcon}>🔒</Text>
                <TextInput
                  style={styles.input}
                  placeholder="En az 8 karakter"
                  placeholderTextColor="rgba(255,255,255,0.3)"
                  value={password}
                  onChangeText={(text) => { setPassword(text); clearError(); }}
                  secureTextEntry={!showPassword}
                />
                <TouchableOpacity
                  onPress={() => setShowPassword(!showPassword)}
                  style={styles.eyeButton}
                >
                  <Text style={styles.eyeIcon}>
                    {showPassword ? '👁️' : '👁️‍🗨️'}
                  </Text>
                </TouchableOpacity>
              </View>
            </View>

            {/* Kayıt Ol Butonu */}
            <TouchableOpacity
              activeOpacity={0.8}
              onPress={handleRegister}
              disabled={isLoading}
              style={styles.registerButtonWrapper}
            >
              <LinearGradient
                colors={isLoading ? ['#555', '#444'] : ['#667eea', '#764ba2']}
                start={{ x: 0, y: 0 }}
                end={{ x: 1, y: 0 }}
                style={styles.registerButton}
              >
                {isLoading ? (
                  <ActivityIndicator color="#fff" />
                ) : (
                  <Text style={styles.registerButtonText}>Kayıt Ol</Text>
                )}
              </LinearGradient>
            </TouchableOpacity>
          </View>

          {/* -------------------------------------------------------- */}
          {/*  Giriş Yap Linki                                          */}
          {/* -------------------------------------------------------- */}
          <View style={styles.bottomLink}>
            <Text style={styles.bottomLinkText}>Zaten hesabınız var mı? </Text>
            <TouchableOpacity onPress={() => navigation.navigate('Login')}>
              <Text style={styles.bottomLinkAction}>Giriş Yap</Text>
            </TouchableOpacity>
          </View>
        </ScrollView>
      </KeyboardAvoidingView>
    </LinearGradient>
  );
}

// ====================================================================
//  Stiller
// ====================================================================
const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
  keyboardView: {
    flex: 1,
  },
  scrollContent: {
    flexGrow: 1,
    justifyContent: 'center',
    paddingHorizontal: 24,
    paddingVertical: 40,
  },
  headerContainer: {
    marginBottom: 28,
  },
  headerTitle: {
    fontSize: 32,
    fontWeight: '800',
    color: '#FFFFFF',
    marginBottom: 8,
  },
  subtitle: {
    fontSize: 15,
    color: 'rgba(255, 255, 255, 0.55)',
    lineHeight: 22,
  },
  formCard: {
    backgroundColor: 'rgba(255, 255, 255, 0.07)',
    borderRadius: 20,
    padding: 24,
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.1)',
  },
  errorContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(239, 68, 68, 0.15)',
    borderRadius: 12,
    padding: 12,
    marginBottom: 16,
    borderWidth: 1,
    borderColor: 'rgba(239, 68, 68, 0.3)',
  },
  errorIcon: {
    fontSize: 16,
    marginRight: 8,
  },
  errorText: {
    color: '#fca5a5',
    fontSize: 13,
    flex: 1,
  },
  inputGroup: {
    marginBottom: 16,
  },
  inputLabel: {
    fontSize: 13,
    fontWeight: '600',
    color: 'rgba(255, 255, 255, 0.7)',
    marginBottom: 8,
    textTransform: 'uppercase',
    letterSpacing: 0.8,
  },
  optionalBadge: {
    fontSize: 11,
    color: 'rgba(255, 255, 255, 0.35)',
    textTransform: 'lowercase',
    fontWeight: '400',
  },
  inputContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(255, 255, 255, 0.08)',
    borderRadius: 14,
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.12)',
    paddingHorizontal: 14,
  },
  inputFieldIcon: {
    fontSize: 18,
    marginRight: 10,
  },
  input: {
    flex: 1,
    paddingVertical: 14,
    fontSize: 16,
    color: '#FFFFFF',
  },
  eyeButton: {
    padding: 8,
  },
  eyeIcon: {
    fontSize: 18,
  },
  registerButtonWrapper: {
    marginTop: 8,
    borderRadius: 16,
    overflow: 'hidden',
    shadowColor: '#667eea',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 12,
    elevation: 8,
  },
  registerButton: {
    paddingVertical: 18,
    alignItems: 'center',
    borderRadius: 16,
  },
  registerButtonText: {
    fontSize: 17,
    fontWeight: '700',
    color: '#FFFFFF',
    letterSpacing: 0.5,
  },
  bottomLink: {
    flexDirection: 'row',
    justifyContent: 'center',
    marginTop: 28,
  },
  bottomLinkText: {
    color: 'rgba(255, 255, 255, 0.5)',
    fontSize: 15,
  },
  bottomLinkAction: {
    color: '#667eea',
    fontSize: 15,
    fontWeight: '700',
  },
});
