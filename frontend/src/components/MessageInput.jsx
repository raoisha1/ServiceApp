import { useState } from 'react';

export default function MessageInput({ onSend, disabled = false }) {
  const [text, setText] = useState('');

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (disabled) {
      return;
    }

    const trimmed = text.trim();
    if (!trimmed) {
      return;
    }

    await Promise.resolve(onSend(trimmed));
    setText('');
  };

  return (
    <form className="message-input" onSubmit={handleSubmit}>
      <textarea
        className="message-input__textarea"
        placeholder="Ask the assistant..."
        value={text}
        onChange={(event) => setText(event.target.value)}
        rows={2}
        disabled={disabled}
      />
      <div className="message-input__actions">
        <button type="submit" className="primary-button" disabled={disabled}>
          Ask AI
        </button>
      </div>
    </form>
  );
}
