/**
 * HomeScreen — Ana Ekran (Placeholder)
 *
 * Başarılı giriş sonrası gösterilen ekran.
 * Sonraki haftalarda Radial Timer, istatistikler ve
 * odalar gibi özellikler eklenecek.
 *
 * Şu an için kullanıcı bilgilerini ve çıkış butonu gösterir.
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
import { useAuth } from '../context/AuthContext';

export default function HomeScreen() {
  const { user, logout } = useAuth();

  // ------------------------------------------------------------------
  //  Çıkış İşlemi
  // ------------------------------------------------------------------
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

      {/* ---------------------------------------------------------- */}
      {/*  Üst Bölüm — Hoş Geldin Mesajı                             */}
      {/* ---------------------------------------------------------- */}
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

      {/* ---------------------------------------------------------- */}
      {/*  İstatistik Kartları (Placeholder)                          */}
      {/* ---------------------------------------------------------- */}
      <View style={styles.statsContainer}>
        <View style={styles.statCard}>
          <Text style={styles.statIcon}>⏱️</Text>
          <Text style={styles.statValue}>0 dk</Text>
          <Text style={styles.statLabel}>Bugünkü Odaklanma</Text>
        </View>
        <View style={styles.statCard}>
          <Text style={styles.statIcon}>🔥</Text>
          <Text style={styles.statValue}>0</Text>
          <Text style={styles.statLabel}>Günlük Seri</Text>
        </View>
      </View>

      {/* ---------------------------------------------------------- */}
      {/*  Orta Bölüm — Zamanlayıcı Placeholder                      */}
      {/* ---------------------------------------------------------- */}
      <View style={styles.timerPlaceholder}>
        <View style={styles.timerCircle}>
          <Text style={styles.timerText}>25:00</Text>
          <Text style={styles.timerMode}>Pomodoro</Text>
        </View>
        <Text style={styles.comingSoon}>
          🚧 Zamanlayıcı Hafta 5'te eklenecek
        </Text>
      </View>

      {/* ---------------------------------------------------------- */}
      {/*  Hızlı Erişim Butonları (Placeholder)                       */}
      {/* ---------------------------------------------------------- */}
      <View style={styles.quickActions}>
        <TouchableOpacity style={styles.actionButton} activeOpacity={0.7}>
          <Text style={styles.actionIcon}>🏠</Text>
          <Text style={styles.actionText}>Odalar</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.actionButton} activeOpacity={0.7}>
          <Text style={styles.actionIcon}>👥</Text>
          <Text style={styles.actionText}>Arkadaşlar</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.actionButton} activeOpacity={0.7}>
          <Text style={styles.actionIcon}>🏆</Text>
          <Text style={styles.actionText}>Liderlik</Text>
        </TouchableOpacity>
      </View>

      {/* ---------------------------------------------------------- */}
      {/*  Çıkış Butonu                                               */}
      {/* ---------------------------------------------------------- */}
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

// ====================================================================
//  Stiller
// ====================================================================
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
    marginBottom: 28,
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
  timerPlaceholder: {
    alignItems: 'center',
    marginBottom: 28,
  },
  timerCircle: {
    width: 180,
    height: 180,
    borderRadius: 90,
    backgroundColor: 'rgba(102, 126, 234, 0.1)',
    borderWidth: 3,
    borderColor: 'rgba(102, 126, 234, 0.3)',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 14,
  },
  timerText: {
    fontSize: 40,
    fontWeight: '200',
    color: '#FFFFFF',
    letterSpacing: 2,
  },
  timerMode: {
    fontSize: 14,
    color: 'rgba(255, 255, 255, 0.45)',
    marginTop: 4,
  },
  comingSoon: {
    fontSize: 13,
    color: 'rgba(255, 255, 255, 0.35)',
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
    paddingVertical: 16,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.1)',
  },
  actionIcon: {
    fontSize: 24,
    marginBottom: 6,
  },
  actionText: {
    fontSize: 12,
    color: 'rgba(255, 255, 255, 0.7)',
    fontWeight: '500',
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
