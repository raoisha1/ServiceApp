export default function ConversationHeader({ conversation, onAskAi, aiBusy }) {
  if (!conversation) {
    return null;
  }

  return (
    <header className="conversation-header">
      <div className="conversation-header__identity">
        <div className="conversation-header__avatar">
          {conversation.customer
            .split(' ')
            .map((part) => part[0])
            .join('')
            .slice(0, 2)
            .toUpperCase()}
        </div>
        <div>
          <h2>{conversation.customer}</h2>
          <p className="conversation-header__subtext">Live chat • Updated {conversation.updatedAt}</p>
        </div>
      </div>
      <div className="conversation-header__actions">
        <button
          type="button"
          className="ghost-button"
          onClick={onAskAi}
          disabled={!onAskAi || aiBusy}
        >
          {aiBusy ? 'AI thinking…' : 'Ask AI'}
        </button>
        <button type="button" className="ghost-button">Transfer</button>
        <button type="button" className="primary-button">Escalate</button>
      </div>
    </header>
  );
}
