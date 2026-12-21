export function readCookie(name: string): string | undefined {
  const cookieString = document.cookie.split('; ').find((cookie) => cookie.startsWith(`${name}=`));
  return cookieString ? decodeURIComponent(cookieString.split('=')[1]!) : undefined;
}
