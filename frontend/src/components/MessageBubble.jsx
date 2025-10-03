const senderStyles = {
  customer: 'message-bubble message-bubble--customer',
  agent: 'message-bubble message-bubble--agent',
  ai: 'message-bubble message-bubble--ai'
};

export default function MessageBubble({ message }) {
  const bubbleClass = senderStyles[message.sender] ?? senderStyles.customer;

  return (
    <article className={bubbleClass}>
      <p>{message.content}</p>
      <span className="message-bubble__timestamp">{message.timestamp}</span>
    </article>
  );
}
