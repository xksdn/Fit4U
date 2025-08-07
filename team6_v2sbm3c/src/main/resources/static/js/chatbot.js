

  document.addEventListener('DOMContentLoaded', function () {
    const chatButton = document.getElementById('chat-button');
    const chatBox = document.getElementById('chat-box');
    const chatClose = document.getElementById('chat-close');
    const chatSend = document.getElementById('chat-send');
    const chatInput = document.getElementById('chat-input');
    const chatMessages = chatBox.querySelector('.chat-messages');

    // 초기에는 챗봇 박스 숨김
    chatBox.style.display = 'none';

    // 💬 버튼 클릭 시 챗봇 박스 토글
    chatButton.addEventListener('click', () => {
      if (chatBox.style.display === 'none') {
        chatBox.style.display = 'flex';
        chatInput.focus();
      } else {
        chatBox.style.display = 'none';
      }
    });

    // × 버튼 클릭 시 챗봇 박스 숨김
    chatClose.addEventListener('click', () => {
      chatBox.style.display = 'none';
    });

    /**
     * 메시지 표시 함수
     * @param {string} message - 표시할 메시지
     * @param {number} type - 0: 왼쪽(봇), 1: 오른쪽(유저)
     */
    function addMessage(message, type) {
      const msgDiv = document.createElement('div');
      msgDiv.classList.add('chat-message');
      if (type === 0) {
        msgDiv.classList.add('bot');
      } else if (type === 1) {
        msgDiv.classList.add('user');
      }
      msgDiv.textContent = message;
      chatMessages.appendChild(msgDiv);
      chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    /**
     * 메시지 전송 함수
     */
    function sendMessage() {
      const msg = chatInput.value.trim();
      if (!msg) return;

      // 1) 유저 메시지 (오른쪽)
      addMessage(msg, 1);

      // 2) fetch로 서버에 전송
      fetch('/chat/send_text_message', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          message_type : 0, // fetch body에는 무조건 0으로 담기
          content : msg
        })
      })
      .then(response => response.json())
      .then(data => {
        // 서버에서 data.message 로 응답받았다고 가정
        const botMessage = data["res"] || '응답이 없습니다.';
        // 3) 봇 메시지 (왼쪽)
        addMessage(botMessage, 0);
      })
      .catch(error => {
        console.error('Error:', error);
        addMessage('서버와의 통신에 실패했습니다.', 0);
      });

      chatInput.value = '';
    }

    // 전송 버튼 클릭 시
    chatSend.addEventListener('click', sendMessage);

    // 엔터키 입력 시 전송
    chatInput.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') {
        sendMessage();
        e.preventDefault();
      }
    });
  });
