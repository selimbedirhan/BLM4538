/**
 * HomeScreen — Ana Ekran
 *
 * Başarılı giriş sonrası gösterilen ekran.
 * - Kullanıcı bilgileri ve günlük istatistikler
 * - TimerScreen'e geçiş butonu (Odaklanmaya Başla)
 * - Hızlı erişim butonları (Odalar, Arkadaşlar, Liderlik — sonraki haftalarda)
 */

import React from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  StatusBar,
  Alert,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { useNavigation } from '@react-navigation/native';
import { NativeStackNavigationProp } from '@react-navigation/native-stack';
import { useAuth } from '../context/AuthContext';
import { MainStackParamList } from '../navigation/AppNavigator';

type HomeNavProp = NativeStackNavigationProp<MainStackParamList, 'Home'>;

export default function HomeScreen() {
  const { user, logout } = useAuth();
  const navigation = useNavigation<HomeNavProp>();

  const handleLogout = () => {
    Alert.alert(
      'Çıkış Yap',
      'Hesabınızdan çıkış yapmak istediğinize emin misiniz?',
      [
        { text: 'İptal', style: 'cancel' },
        { text: 'Çıkış Yap', style: 'destructive', onPress: logout },
      ]
    );
  };

  return (
    <LinearGradient
      colors={['#0f0c29', '#302b63', '#24243e']}
      style={styles.container}
    >
      <StatusBar barStyle="light-content" />

      {/* ── Üst — Hoş Geldin ───────────────────────────────────── */}
      <View style={styles.header}>
        <View style={styles.avatarContainer}>
          <Text style={styles.avatarText}>
            {(user?.displayName || user?.username || '?').charAt(0).toUpperCase()}
          </Text>
        </View>
        <Text style={styles.greeting}>
          Merhaba, {user?.displayName || user?.username} 👋
        </Text>
        <Text style={styles.email}>{user?.email}</Text>
      </View>

      {/* ── İstatistik Kartları ─────────────────────────────────── */}
      <View style={styles.statsContainer}>
        <View style={styles.statCard}>
          <Text style={styles.statIcon}>⏱️</Text>
          <Text style={styles.statValue}>
            {(user as any)?.totalFocusMinutes ?? 0} dk
          </Text>
          <Text style={styles.statLabel}>Toplam Odaklanma</Text>
        </View>
        <View style={styles.statCard}>
          <Text style={styles.statIcon}>🔥</Text>
          <Text style={styles.statValue}>{(user as any)?.currentStreak ?? 0}</Text>
          <Text style={styles.statLabel}>Günlük Seri</Text>
        </View>
      </View>

      {/* ── Odaklanmaya Başla Butonu ────────────────────────────── */}
      <TouchableOpacity
        style={styles.startButton}
        activeOpacity={0.85}
        onPress={() => navigation.navigate('Timer')}
      >
        <LinearGradient
          colors={['#667eea', '#764ba2']}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 0 }}
          style={styles.startButtonGradient}
        >
          <Text style={styles.startButtonText}>▶  Odaklanmaya Başla</Text>
        </LinearGradient>
      </TouchableOpacity>

      {/* ── Hızlı Erişim Butonları ─────────────────────────────── */}
      <View style={styles.quickActions}>
        <TouchableOpacity style={styles.actionButton} activeOpacity={0.7}>
          <Text style={styles.actionIcon}>🏠</Text>
          <Text style={styles.actionText}>Odalar</Text>
          <Text style={styles.comingSoon}>Hafta 6</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.actionButton} activeOpacity={0.7}>
          <Text style={styles.actionIcon}>👥</Text>
          <Text style={styles.actionText}>Arkadaşlar</Text>
          <Text style={styles.comingSoon}>Hafta 8</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.actionButton} activeOpacity={0.7}>
          <Text style={styles.actionIcon}>🏆</Text>
          <Text style={styles.actionText}>Liderlik</Text>
          <Text style={styles.comingSoon}>Hafta 9</Text>
        </TouchableOpacity>
      </View>

      {/* ── Çıkış ──────────────────────────────────────────────── */}
      <TouchableOpacity
        style={styles.logoutButton}
        activeOpacity={0.7}
        onPress={handleLogout}
      >
        <Text style={styles.logoutText}>🚪 Çıkış Yap</Text>
      </TouchableOpacity>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    paddingHorizontal: 24,
    paddingTop: 60,
    paddingBottom: 30,
  },
  header: {
    alignItems: 'center',
    marginBottom: 28,
  },
  avatarContainer: {
    width: 72,
    height: 72,
    borderRadius: 36,
    backgroundColor: 'rgba(102, 126, 234, 0.3)',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 14,
    borderWidth: 2,
    borderColor: 'rgba(102, 126, 234, 0.5)',
  },
  avatarText: {
    fontSize: 32,
    fontWeight: '700',
    color: '#667eea',
  },
  greeting: {
    fontSize: 24,
    fontWeight: '700',
    color: '#FFFFFF',
    marginBottom: 4,
  },
  email: {
    fontSize: 14,
    color: 'rgba(255, 255, 255, 0.45)',
  },
  statsContainer: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 24,
  },
  statCard: {
    flex: 1,
    backgroundColor: 'rgba(255, 255, 255, 0.07)',
    borderRadius: 16,
    padding: 18,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.1)',
  },
  statIcon: {
    fontSize: 24,
    marginBottom: 8,
  },
  statValue: {
    fontSize: 22,
    fontWeight: '800',
    color: '#FFFFFF',
    marginBottom: 4,
  },
  statLabel: {
    fontSize: 12,
    color: 'rgba(255, 255, 255, 0.5)',
    textAlign: 'center',
  },
  startButton: {
    borderRadius: 18,
    overflow: 'hidden',
    marginBottom: 24,
    shadowColor: '#667eea',
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.4,
    shadowRadius: 12,
    elevation: 8,
  },
  startButtonGradient: {
    paddingVertical: 18,
    alignItems: 'center',
  },
  startButtonText: {
    color: '#fff',
    fontSize: 18,
    fontWeight: '700',
    letterSpacing: 0.5,
  },
  quickActions: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 28,
  },
  actionButton: {
    flex: 1,
    backgroundColor: 'rgba(255, 255, 255, 0.07)',
    borderRadius: 14,
    paddingVertical: 14,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.1)',
  },
  actionIcon: {
    fontSize: 22,
    marginBottom: 4,
  },
  actionText: {
    fontSize: 12,
    color: 'rgba(255, 255, 255, 0.7)',
    fontWeight: '500',
    marginBottom: 2,
  },
  comingSoon: {
    fontSize: 10,
    color: 'rgba(255,255,255,0.3)',
  },
  logoutButton: {
    alignItems: 'center',
    paddingVertical: 14,
    marginTop: 'auto',
  },
  logoutText: {
    color: 'rgba(255, 255, 255, 0.4)',
    fontSize: 15,
    fontWeight: '500',
  },
});
