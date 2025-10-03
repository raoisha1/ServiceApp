export default function ConversationList({ conversations, value, onSelect }) {
  return (
    <ul className="conversation-list">
      {conversations.map((conversation) => {
        const isActive = conversation.id === value;
        return (
          <li
            key={conversation.id}
            className={isActive ? 'conversation-item conversation-item--active' : 'conversation-item'}
            onClick={() => onSelect(conversation.id)}
            role="button"
            tabIndex={0}
            onKeyDown={(event) => {
              if (event.key === 'Enter' || event.key === ' ') {
                onSelect(conversation.id);
              }
            }}
          >
            <div className="conversation-item__initials">
              {conversation.customer
                .split(' ')
                .map((part) => part[0])
                .join('')
                .slice(0, 2)
                .toUpperCase()}
            </div>
            <div className="conversation-item__meta">
              <div className="conversation-item__header">
                <span>{conversation.customer}</span>
                <span className="conversation-item__timestamp">{conversation.updatedAt}</span>
              </div>
              <p className="conversation-item__preview">{conversation.lastMessage}</p>
            </div>
          </li>
        );
      })}
    </ul>
  );
}
