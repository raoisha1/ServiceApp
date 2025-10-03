import { useCallback, useEffect, useMemo, useState } from 'react';
import ChatWindow from './components/ChatWindow.jsx';
import ConversationList from './components/ConversationList.jsx';
import ConversationHeader from './components/ConversationHeader.jsx';

const formatTime = (isoTimestamp) => {
  if (!isoTimestamp) {
    return '';
  }
  const date = new Date(isoTimestamp);
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
};

const toConversationView = (conversation) => ({
  id: conversation.id,
  customer: conversation.customerName,
  lastMessage: conversation.lastMessage,
  updatedAt: formatTime(conversation.updatedAt)
});

const toMessageView = (message) => ({
  id: message.id,
  sender: message.sender.toLowerCase(),
  content: message.content,
  timestamp: formatTime(message.createdAt)
});

async function fetchJson(url, options = {}) {
  const response = await fetch(url, options);
  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `Request to ${url} failed with status ${response.status}`);
  }
  return response.json();
}

export default function App() {
  const [conversations, setConversations] = useState([]);
  const [selectedConversation, setSelectedConversation] = useState(null);
  const [messagesByConversation, setMessagesByConversation] = useState({});
  const [loadingConversations, setLoadingConversations] = useState(true);
  const [loadingMessages, setLoadingMessages] = useState(false);
  const [aiBusy, setAiBusy] = useState(false);
  const [error, setError] = useState('');

  const refreshConversations = useCallback(async () => {
    setLoadingConversations(true);
    setError('');

    try {
      const data = await fetchJson('/api/conversations');
      const mapped = data.map(toConversationView);
      setConversations(mapped);

      if (mapped.length > 0 && !mapped.some((conv) => conv.id === selectedConversation)) {
        setSelectedConversation(mapped[0].id);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoadingConversations(false);
    }
  }, [selectedConversation]);

  useEffect(() => {
    refreshConversations();
  }, [refreshConversations]);

  useEffect(() => {
    if (!selectedConversation) {
      return;
    }

    const conversationId = selectedConversation;
    let cancelled = false;
    setLoadingMessages(true);
    setError('');

    fetchJson(`/api/conversations/${conversationId}/messages`)
      .then((data) => {
        if (cancelled) {
          return;
        }
        setMessagesByConversation((prev) => ({
          ...prev,
          [conversationId]: data.map(toMessageView)
        }));
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err.message);
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoadingMessages(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [selectedConversation]);

  const handleAskAi = useCallback(
    async (messageText = '') => {
      if (!selectedConversation || aiBusy) {
        return;
      }

      const conversationId = selectedConversation;
      const trimmedMessage = messageText.trim();

      if (messageText.length > 0 && !trimmedMessage) {
        return;
      }

      setError('');
      setAiBusy(true);
      if (trimmedMessage) {
        setLoadingMessages(true);
      }

      const options = trimmedMessage
        ? {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: trimmedMessage })
          }
        : { method: 'POST' };

      try {
        await fetchJson(`/api/conversations/${conversationId}/assist`, options);

        const updatedMessages = await fetchJson(`/api/conversations/${conversationId}/messages`);
        setMessagesByConversation((prev) => ({
          ...prev,
          [conversationId]: updatedMessages.map(toMessageView)
        }));

        await refreshConversations();
      } catch (err) {
        setError(err.message);
      } finally {
        setAiBusy(false);
        setLoadingMessages(false);
      }
    },
    [aiBusy, refreshConversations, selectedConversation]
  );

  const handleMessageSubmit = useCallback(
    async (text) => {
      await handleAskAi(text);
    },
    [handleAskAi]
  );

  const handleCreateConversation = useCallback(async () => {
    const customerName = window.prompt('Customer name');
    if (!customerName || !customerName.trim()) {
      return;
    }

    setError('');

    try {
      const created = await fetchJson('/api/conversations', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ customerName: customerName.trim() })
      });

      setConversations((prev) => {
        const mapped = [toConversationView(created), ...prev];
        return mapped;
      });
      setSelectedConversation(created.id);
      setMessagesByConversation((prev) => ({
        ...prev,
        [created.id]: []
      }));
    } catch (err) {
      setError(err.message);
    }
  }, []);

  const activeConversation = useMemo(
    () => conversations.find((conv) => conv.id === selectedConversation) ?? null,
    [conversations, selectedConversation]
  );

  const messages = activeConversation ? messagesByConversation[selectedConversation] ?? [] : [];
  const canAskAi = Boolean(activeConversation && messages.length > 0);

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="sidebar__header">
          <div>
            <h1>Conversations</h1>
            <p className="sidebar__subtitle">AI-assisted support inbox</p>
          </div>
          <button type="button" className="primary-button" onClick={handleCreateConversation}>
            New conversation
          </button>
        </div>
        {loadingConversations ? (
          <p className="sidebar__subtitle" style={{ padding: '0 24px 16px' }}>
            Loading conversations...
          </p>
        ) : (
          <ConversationList
            conversations={conversations}
            value={selectedConversation}
            onSelect={setSelectedConversation}
          />
        )}
      </aside>
      <main className="conversation-area">
        {error ? (
          <div style={{ padding: '16px 32px', color: '#b91c1c' }}>⚠️ {error}</div>
        ) : null}
        <ConversationHeader
          conversation={activeConversation}
          onAskAi={canAskAi ? () => handleAskAi('') : undefined}
          aiBusy={aiBusy}
        />
        {loadingMessages && activeConversation ? (
          <div style={{ padding: '16px 32px', color: '#6b7785' }}>Loading messages…</div>
        ) : null}
        <ChatWindow messages={messages} onSendMessage={handleMessageSubmit} inputDisabled={aiBusy} />
      </main>
    </div>
  );
}
