import { defineStore } from 'pinia';
import { ref } from 'vue';
import { TSnackbarColor } from '@/infrastructure/utils/TSnackbarColor.ts';

type SnackbarLocation = 'top left' | 'top right' | 'bottom left' | 'bottom right' | 'top center';

export const useNotificationStore = defineStore('notification', () => {
  const snackbarVisible = ref(false);
  const snackbarMessage = ref('');
  const snackbarColor = ref(TSnackbarColor.ERROR);
  const snackbarLocation = ref<SnackbarLocation>('top right');
  const snackbarTimeout = ref(3000);

  function showSnackbar(
    message: string | null | undefined,
    color: TSnackbarColor,
    location: SnackbarLocation = 'top right',
    timeout: number = 3000,
  ) {
    if (snackbarVisible.value) {
      return;
    }
    snackbarMessage.value = message ?? 'An unexpected error occurred.';
    snackbarColor.value = color;
    snackbarVisible.value = true;
    snackbarLocation.value = location;
    snackbarTimeout.value = timeout;
  }

  return {
    snackbarVisible,
    snackbarMessage,
    snackbarColor,
    showSnackbar,
    snackbarLocation,
    snackbarTimeout,
  };
});
