export interface ChatMessage {
  id: number;
  userMessage: string;
  aiResponse: string;
  createdAt: string;
}

export interface ChatRequest {
  message: string;
}

export interface ChatResponse {
  messageId: number;
  userMessage: string;
  aiResponse: string;
  timestamp: string;
  contextUsed: {
    historyMessages: number;
    workoutDays: number;
    mealDays: number;
    hasUserProfile: boolean;
  };
}

export interface ChatHistory {
  content: ChatMessage[];
  totalPages: number;
  totalElements: number;
}
