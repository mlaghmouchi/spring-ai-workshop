import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export interface DocumentMetadata {
  id: string;
  fileName: string;
  contentType: string;
  fileSize: number;
  chunkCount: number;
  uploadedAt: string;
  processedAt: string;
  processingStatus: string;
}

export interface RetrievedChunk {
  chunkId: string;
  text: string;
  similarityScore: number | null;
  documentId: string;
  documentName: string;
  chunkIndex: number;
  startCharIndex: number;
  endCharIndex: number;
}

export interface QueryResult {
  answer: string;
  retrievedChunks: RetrievedChunk[];
  confidenceScore: number;
  modelUsed: string;
  processingTimeMs: number;
  tokensUsed?: number;
}

export interface ComparisonMetrics {
  averageConfidenceSpring: number;
  averageConfidenceLangChain: number;
  chunksRetrievedSpring: number;
  chunksRetrievedLangChain: number;
  processingTimeSpring: number;
  processingTimeLangChain: number;
  answerLengthSpring: number;
  answerLengthLangChain: number;
}

export interface ComparisonResult {
  springAiAnswer: QueryResult;
  langChain4jAnswer: QueryResult;
  retrievedChunksSpring: RetrievedChunk[];
  retrievedChunksLangChain: RetrievedChunk[];
  metrics: ComparisonMetrics;
}

// Document APIs
export const documentApi = {
  upload: async (file: File): Promise<DocumentMetadata> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await api.post<DocumentMetadata>('/documents', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getAll: async (): Promise<DocumentMetadata[]> => {
    const response = await api.get<DocumentMetadata[]>('/documents');
    return response.data;
  },

  getById: async (id: string): Promise<DocumentMetadata> => {
    const response = await api.get<DocumentMetadata>(`/documents/${id}`);
    return response.data;
  },

  delete: async (id: string): Promise<void> => {
    await api.delete(`/documents/${id}`);
  },
};

// Query APIs
export const queryApi = {
  askSpring: async (question: string, topK: number = 5, documentId?: string): Promise<QueryResult> => {
    const params: any = { question, topK };
    if (documentId) params.documentId = documentId;
    const response = await api.post<QueryResult>('/ask/spring', null, { params });
    return response.data;
  },

  askLangChain: async (question: string, topK: number = 5, documentId?: string): Promise<QueryResult> => {
    const params: any = { question, topK };
    if (documentId) params.documentId = documentId;
    const response = await api.post<QueryResult>('/ask/langchain', null, { params });
    return response.data;
  },

  ask: async (question: string, framework: 'spring' | 'langchain', topK: number = 5, documentId?: string): Promise<QueryResult> => {
    const params: any = { question, framework, topK };
    if (documentId) params.documentId = documentId;
    const response = await api.post<QueryResult>('/ask', null, { params });
    return response.data;
  },

  compare: async (question: string, topK: number = 5, documentId?: string): Promise<ComparisonResult> => {
    const params: any = { question, topK };
    if (documentId) params.documentId = documentId;
    const response = await api.post<ComparisonResult>('/ask/compare', null, { params });
    return response.data;
  },
};

// Health APIs
export const healthApi = {
  check: async (): Promise<{ status: string; application: string; timestamp: number }> => {
    const response = await api.get('/health');
    return response.data;
  },

  ready: async (): Promise<{ status: string; application: string }> => {
    const response = await api.get('/health/ready');
    return response.data;
  },
};

export default api;

