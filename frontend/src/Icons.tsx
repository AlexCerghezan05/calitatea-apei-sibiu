// Icons from the approved mocks (docs/design/mocks), one SVG sprite for the whole app.
export function IconSprite() {
  return (
    <svg width="0" height="0" style={{ position: 'absolute' }} aria-hidden="true">
      <symbol id="i-drop" viewBox="0 0 24 24">
        <path fill="currentColor" d="M12 2.7c-.3 0-.5.1-.7.3C9.6 5 5 10.6 5 14.6A7 7 0 0 0 19 14.6c0-4-4.6-9.6-6.3-11.6a1 1 0 0 0-.7-.3Z" />
      </symbol>
      <symbol id="i-bun" viewBox="0 0 24 24">
        <path fill="currentColor" d="M9.5 16.6 4.9 12l1.4-1.4 3.2 3.2 8.2-8.2 1.4 1.4-9.6 9.6Z" />
      </symbol>
      <symbol id="i-date-vechi" viewBox="0 0 24 24">
        <path fill="currentColor" d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm0 2a8 8 0 1 1 0 16 8 8 0 0 1 0-16Zm1 3h-2v6l5 3 1-1.7-4-2.3V7Z" />
      </symbol>
      <symbol id="i-depasire" viewBox="0 0 24 24">
        <path fill="currentColor" d="M11 6h2v8h-2V6Zm0 10h2v2h-2v-2Z" />
      </symbol>
      <symbol id="i-search" viewBox="0 0 24 24">
        <path fill="currentColor" d="M10 3a7 7 0 1 1-4.2 12.6l-3.1 3.1-1.4-1.4 3.1-3.1A7 7 0 0 1 10 3Zm0 2a5 5 0 1 0 0 10 5 5 0 0 0 0-10Z" />
      </symbol>
      <symbol id="i-alert" viewBox="0 0 24 24">
        <path fill="currentColor" d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm-1 5h2v7h-2V7Zm0 9h2v2h-2v-2Z" />
      </symbol>
      <symbol id="i-clock" viewBox="0 0 24 24">
        <path fill="currentColor" d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm0 2a8 8 0 1 1 0 16 8 8 0 0 1 0-16Zm1 3h-2v6l5 3 1-1.7-4-2.3V7Z" />
      </symbol>
      <symbol id="i-sun" viewBox="0 0 24 24">
        <path fill="currentColor" d="M12 7a5 5 0 1 1 0 10 5 5 0 0 1 0-10Zm0 2a3 3 0 1 0 0 6 3 3 0 0 0 0-6ZM11 1h2v3h-2V1Zm0 19h2v3h-2v-3ZM1 11h3v2H1v-2Zm19 0h3v2h-3v-2ZM4.2 5.6l1.4-1.4 2.1 2.1-1.4 1.4-2.1-2.1Zm12.1 12.1 1.4-1.4 2.1 2.1-1.4 1.4-2.1-2.1ZM18.4 4.2l1.4 1.4-2.1 2.1-1.4-1.4 2.1-2.1ZM6.3 16.3l1.4 1.4-2.1 2.1-1.4-1.4 2.1-2.1Z" />
      </symbol>
      <symbol id="i-moon" viewBox="0 0 24 24">
        <path fill="currentColor" d="M14.5 2.5a1 1 0 0 1 .9 1.4A7.5 7.5 0 0 0 20.1 14a1 1 0 0 1 1.4.9A10 10 0 1 1 14.5 2.5Zm-2 2.2a8 8 0 1 0 6.8 11.2A9.5 9.5 0 0 1 12.5 4.7Z" />
      </symbol>
    </svg>
  )
}

export function Icon({ name, size }: { name: string; size: number }) {
  return (
    <svg width={size} height={size} aria-hidden="true">
      <use href={`#i-${name}`} />
    </svg>
  )
}
