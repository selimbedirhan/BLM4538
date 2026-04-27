/**
 * TimerScreen.tsx — Radial Timer Ana Ekranı
 *
 * 5. Hafta: Odaklanma zamanlayıcısı ekranı.
 *
 * Özellikler:
 * - Mod seçimi: Pomodoro (25dk), Deep Work (50dk), Serbest
 * - SVG tabanlı dairesel ilerleme çemberi (Animated API)
 * - Süre başlatma, duraklatma, devam ettirme, tamamlama, iptal
 * - Backend API entegrasyonu (useTimer hook aracılığıyla)
 * - Oturum tamamlanınca başarı bildirimi
 */

import React, { useCallback, useState } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  StatusBar,
  Alert,
  ActivityIndicator,
  ScrollView,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import Svg, { Circle } from 'react-native-svg';
import { useTimer, MODE_DURATIONS } from '../hooks/useTimer';
import { FocusMode } from '../api/sessionApi';


// ─────────────────────────────────────────────────────────────────────
//  Yardımcı: Saniyeyi MM:SS formatına çevir
// ─────────────────────────────────────────────────────────────────────
function formatTime(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

// ─────────────────────────────────────────────────────────────────────
//  Mod Konfigürasyonu
// ─────────────────────────────────────────────────────────────────────
const MODES: { key: FocusMode; label: string; emoji: string; color: string }[] = [
  { key: 'POMODORO',  label: 'Pomodoro',  emoji: '🍅', color: '#ef4444' },
  { key: 'DEEP_WORK', label: 'Derin İş',  emoji: '🧠', color: '#8b5cf6' },
  { key: 'FREE',      label: 'Serbest',   emoji: '⏱️', color: '#10b981' },
];

// ─────────────────────────────────────────────────────────────────────
//  Dairesel İlerleme Bileşeni
// ─────────────────────────────────────────────────────────────────────
const RADIUS = 110;
const STROKE = 10;
const CIRCUMFERENCE = 2 * Math.PI * RADIUS;
const SIZE = (RADIUS + STROKE) * 2;

interface RadialProgressProps {
  progress: number;   // 0–1
  color: string;
  children: React.ReactNode;
}

function RadialProgress({ progress, color, children }: RadialProgressProps) {
  const strokeDashoffset = CIRCUMFERENCE * (1 - progress);
  return (
    <View style={{ width: SIZE, height: SIZE, alignItems: 'center', justifyContent: 'center' }}>
      <Svg width={SIZE} height={SIZE} style={{ position: 'absolute' }}>
        {/* Arka plan çemberi */}
        <Circle
          cx={SIZE / 2}
          cy={SIZE / 2}
          r={RADIUS}
          stroke="rgba(255,255,255,0.08)"
          strokeWidth={STROKE}
          fill="none"
        />
        {/* İlerleme çemberi */}
        <Circle
          cx={SIZE / 2}
          cy={SIZE / 2}
          r={RADIUS}
          stroke={color}
          strokeWidth={STROKE}
          fill="none"
          strokeDasharray={`${CIRCUMFERENCE} ${CIRCUMFERENCE}`}
          strokeDashoffset={strokeDashoffset}
          strokeLinecap="round"
          rotation="-90"
          origin={`${SIZE / 2}, ${SIZE / 2}`}
        />
      </Svg>
      {children}
    </View>
  );
}

// ─────────────────────────────────────────────────────────────────────
//  Ana Ekran
// ─────────────────────────────────────────────────────────────────────
export default function TimerScreen() {
  const [completedCount, setCompletedCount] = useState(0);

  const onCompleted = useCallback(() => {
    setCompletedCount(prev => prev + 1);
    Alert.alert('🎉 Tebrikler!', 'Odaklanma oturumu tamamlandı. İstatistikleriniz güncellendi.');
  }, []);

  const {
    mode,
    setMode,
    displaySeconds,
    status,
    error,
    isLoading,
    handleStart,
    handlePause,
    handleResume,
    handleFinish,
    handleCancel,
    progress,
  } = useTimer(onCompleted);

  const currentModeConfig = MODES.find(m => m.key === mode)!;

  // ─── Kontrol butonlarını belirle ─────────────────────────────────
  const renderControls = () => {
    if (status === 'idle') {
      return (
        <TouchableOpacity
          style={[styles.primaryButton, { backgroundColor: currentModeConfig.color }]}
          onPress={handleStart}
          activeOpacity={0.85}
          disabled={isLoading}
        >
          {isLoading ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <Text style={styles.primaryButtonText}>▶  Başlat</Text>
          )}
        </TouchableOpacity>
      );
    }

    if (status === 'running') {
      return (
        <View style={styles.controlRow}>
          <TouchableOpacity
            style={[styles.secondaryButton, { borderColor: 'rgba(255,255,255,0.2)' }]}
            onPress={handlePause}
            disabled={isLoading}
            activeOpacity={0.8}
          >
            {isLoading ? <ActivityIndicator color="#fff" size="small" /> : <Text style={styles.secondaryButtonText}>⏸  Duraklat</Text>}
          </TouchableOpacity>
          <TouchableOpacity
            style={[styles.primaryButton, { backgroundColor: currentModeConfig.color, flex: 1 }]}
            onPress={handleFinish}
            disabled={isLoading}
            activeOpacity={0.85}
          >
            <Text style={styles.primaryButtonText}>✓  Tamamla</Text>
          </TouchableOpacity>
        </View>
      );
    }

    // paused
    return (
      <View style={styles.controlRow}>
        <TouchableOpacity
          style={[styles.secondaryButton, { borderColor: '#ef4444' }]}
          onPress={handleCancel}
          disabled={isLoading}
          activeOpacity={0.8}
        >
          <Text style={[styles.secondaryButtonText, { color: '#ef4444' }]}>✕  İptal</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[styles.primaryButton, { backgroundColor: currentModeConfig.color, flex: 1 }]}
          onPress={handleResume}
          disabled={isLoading}
          activeOpacity={0.85}
        >
          {isLoading ? <ActivityIndicator color="#fff" /> : <Text style={styles.primaryButtonText}>▶  Devam Et</Text>}
        </TouchableOpacity>
      </View>
    );
  };

  return (
    <LinearGradient colors={['#0f0c29', '#302b63', '#24243e']} style={styles.container}>
      <StatusBar barStyle="light-content" />
      <ScrollView
        contentContainerStyle={styles.scroll}
        showsVerticalScrollIndicator={false}
      >
        {/* ── Başlık ─────────────────────────────────────────────── */}
        <Text style={styles.title}>Odaklanma Zamanlayıcısı</Text>

        {/* ── Mod Seçici ─────────────────────────────────────────── */}
        <View style={styles.modeSelector}>
          {MODES.map(m => (
            <TouchableOpacity
              key={m.key}
              style={[
                styles.modeChip,
                mode === m.key && { backgroundColor: m.color, borderColor: m.color },
              ]}
              onPress={() => setMode(m.key)}
              disabled={status !== 'idle'}
              activeOpacity={0.8}
            >
              <Text style={styles.modeEmoji}>{m.emoji}</Text>
              <Text style={[
                styles.modeLabel,
                mode === m.key && { color: '#fff', fontWeight: '700' },
              ]}>
                {m.label}
              </Text>
            </TouchableOpacity>
          ))}
        </View>

        {/* ── Radial Timer ───────────────────────────────────────── */}
        <View style={styles.timerContainer}>
          <RadialProgress progress={progress} color={currentModeConfig.color}>
            <View style={styles.timerInner}>
              <Text style={styles.timerTime}>{formatTime(displaySeconds)}</Text>
              <Text style={[styles.timerModeLabel, { color: currentModeConfig.color }]}>
                {currentModeConfig.emoji}  {currentModeConfig.label}
              </Text>
              {status === 'paused' && (
                <Text style={styles.pausedBadge}>⏸ Duraklatıldı</Text>
              )}
            </View>
          </RadialProgress>
        </View>

        {/* ── Hata Mesajı ────────────────────────────────────────── */}
        {error && (
          <View style={styles.errorBox}>
            <Text style={styles.errorText}>⚠️  {error}</Text>
          </View>
        )}

        {/* ── Kontrol Butonları ──────────────────────────────────── */}
        <View style={styles.controlsContainer}>
          {renderControls()}
        </View>

        {/* ── Tamamlanan Oturum Sayacı ───────────────────────────── */}
        {completedCount > 0 && (
          <View style={styles.completedBadge}>
            <Text style={styles.completedText}>
              🏆  Bu oturumda {completedCount} tamamlandı
            </Text>
          </View>
        )}

        {/* ── Mod Açıklaması ─────────────────────────────────────── */}
        <View style={styles.infoCard}>
          {mode === 'POMODORO' && (
            <Text style={styles.infoText}>
              🍅 <Text style={{ fontWeight: '700' }}>Pomodoro Tekniği:</Text> 25 dakika odaklan, 5 dakika mola ver. Tekrar et.
            </Text>
          )}
          {mode === 'DEEP_WORK' && (
            <Text style={styles.infoText}>
              🧠 <Text style={{ fontWeight: '700' }}>Derin İş:</Text> 50 dakika kesintisiz odak. En zor işlerin için ideal.
            </Text>
          )}
          {mode === 'FREE' && (
            <Text style={styles.infoText}>
              ⏱️ <Text style={{ fontWeight: '700' }}>Serbest:</Text> Kendi hızında çalış. İstediğin zaman tamamla.
            </Text>
          )}
        </View>
      </ScrollView>
    </LinearGradient>
  );
}

// ─────────────────────────────────────────────────────────────────────
//  Stiller
// ─────────────────────────────────────────────────────────────────────
const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
  scroll: {
    paddingHorizontal: 24,
    paddingTop: 64,
    paddingBottom: 48,
    alignItems: 'center',
  },
  title: {
    fontSize: 20,
    fontWeight: '700',
    color: '#fff',
    marginBottom: 24,
    letterSpacing: 0.5,
  },
  // ── Mod Seçici ────────────────────────────────────────────────────
  modeSelector: {
    flexDirection: 'row',
    gap: 10,
    marginBottom: 36,
  },
  modeChip: {
    flex: 1,
    paddingVertical: 10,
    paddingHorizontal: 6,
    borderRadius: 12,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.15)',
    backgroundColor: 'rgba(255,255,255,0.05)',
  },
  modeEmoji: {
    fontSize: 20,
    marginBottom: 4,
  },
  modeLabel: {
    fontSize: 11,
    color: 'rgba(255,255,255,0.6)',
    fontWeight: '500',
  },
  // ── Timer ─────────────────────────────────────────────────────────
  timerContainer: {
    marginBottom: 32,
  },
  timerInner: {
    alignItems: 'center',
    justifyContent: 'center',
  },
  timerTime: {
    fontSize: 52,
    fontWeight: '200',
    color: '#fff',
    letterSpacing: 3,
    fontVariant: ['tabular-nums'],
  },
  timerModeLabel: {
    fontSize: 14,
    fontWeight: '600',
    marginTop: 6,
  },
  pausedBadge: {
    marginTop: 8,
    fontSize: 12,
    color: 'rgba(255,255,255,0.5)',
  },
  // ── Kontrol Butonları ──────────────────────────────────────────────
  controlsContainer: {
    width: '100%',
    marginBottom: 20,
  },
  controlRow: {
    flexDirection: 'row',
    gap: 12,
  },
  primaryButton: {
    height: 54,
    borderRadius: 16,
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 24,
    width: '100%',
  },
  primaryButtonText: {
    color: '#fff',
    fontSize: 17,
    fontWeight: '700',
    letterSpacing: 0.5,
  },
  secondaryButton: {
    height: 54,
    borderRadius: 16,
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 20,
    borderWidth: 1.5,
    backgroundColor: 'transparent',
    minWidth: 110,
  },
  secondaryButtonText: {
    color: 'rgba(255,255,255,0.8)',
    fontSize: 15,
    fontWeight: '600',
  },
  // ── Hata ─────────────────────────────────────────────────────────
  errorBox: {
    backgroundColor: 'rgba(239,68,68,0.15)',
    borderRadius: 12,
    paddingVertical: 12,
    paddingHorizontal: 16,
    borderWidth: 1,
    borderColor: 'rgba(239,68,68,0.3)',
    marginBottom: 16,
    width: '100%',
  },
  errorText: {
    color: '#fca5a5',
    fontSize: 13,
    textAlign: 'center',
  },
  // ── Tamamlanan Rozet ───────────────────────────────────────────────
  completedBadge: {
    backgroundColor: 'rgba(16,185,129,0.15)',
    borderRadius: 12,
    paddingVertical: 10,
    paddingHorizontal: 16,
    borderWidth: 1,
    borderColor: 'rgba(16,185,129,0.3)',
    marginBottom: 20,
    width: '100%',
  },
  completedText: {
    color: '#6ee7b7',
    fontSize: 13,
    textAlign: 'center',
    fontWeight: '600',
  },
  // ── Bilgi Kartı ───────────────────────────────────────────────────
  infoCard: {
    backgroundColor: 'rgba(255,255,255,0.05)',
    borderRadius: 14,
    padding: 16,
    width: '100%',
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.08)',
  },
  infoText: {
    color: 'rgba(255,255,255,0.55)',
    fontSize: 13,
    lineHeight: 20,
    textAlign: 'center',
  },
});
