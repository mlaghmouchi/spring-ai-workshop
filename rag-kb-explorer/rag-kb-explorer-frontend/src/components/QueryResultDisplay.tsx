import { useState } from 'react';
import { CheckCircle2, Clock, TrendingUp, FileText } from 'lucide-react';
import { QueryResult, RetrievedChunk } from '../services/api';

interface QueryResultDisplayProps {
  result: QueryResult;
}

export default function QueryResultDisplay({ result }: QueryResultDisplayProps) {
  const [expandedChunks, setExpandedChunks] = useState<Set<string>>(new Set());

  const toggleChunk = (chunkId: string) => {
    const newExpanded = new Set(expandedChunks);
    if (newExpanded.has(chunkId)) {
      newExpanded.delete(chunkId);
    } else {
      newExpanded.add(chunkId);
    }
    setExpandedChunks(newExpanded);
  };

  return (
    <div className="bg-white rounded-lg shadow-md p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h3 className="text-lg font-semibold text-gray-800">Answer</h3>
        <div className="flex items-center gap-4 text-sm text-gray-600">
          <span className="flex items-center gap-1">
            <Clock className="w-4 h-4" />
            {result.processingTimeMs}ms
          </span>
          <span className="flex items-center gap-1">
            <TrendingUp className="w-4 h-4" />
            {(result.confidenceScore * 100).toFixed(1)}% confidence
          </span>
        </div>
      </div>

      <div className="bg-gray-50 rounded-lg p-4 border-l-4 border-primary-500">
        <p className="text-gray-800 whitespace-pre-wrap">{result.answer}</p>
      </div>

      <div>
        <div className="flex items-center gap-2 mb-3">
          <FileText className="w-5 h-5 text-primary-600" />
          <h4 className="font-medium text-gray-800">
            Retrieved Chunks ({result.retrievedChunks.length})
          </h4>
        </div>

        <div className="space-y-3">
          {result.retrievedChunks.map((chunk, index) => (
            <ChunkCard
              key={chunk.chunkId}
              chunk={chunk}
              index={index}
              isExpanded={expandedChunks.has(chunk.chunkId)}
              onToggle={() => toggleChunk(chunk.chunkId)}
            />
          ))}
        </div>
      </div>

      <div className="text-xs text-gray-500 pt-4 border-t">
        Model: {result.modelUsed}
      </div>
    </div>
  );
}

function ChunkCard({
  chunk,
  index,
  isExpanded,
  onToggle,
}: {
  chunk: RetrievedChunk;
  index: number;
  isExpanded: boolean;
  onToggle: () => void;
}) {
  return (
    <div className="border border-gray-200 rounded-lg overflow-hidden">
      <button
        onClick={onToggle}
        className="w-full px-4 py-3 bg-gray-50 hover:bg-gray-100 transition-colors flex items-center justify-between text-left"
      >
        <div className="flex items-center gap-3">
          <span className="w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center text-sm font-medium">
            {index + 1}
          </span>
          <div>
            <p className="text-sm font-medium text-gray-800">{chunk.documentName}</p>
            <p className="text-xs text-gray-500">
              Chunk {chunk.chunkIndex} • {chunk.similarityScore ? (chunk.similarityScore * 100).toFixed(1) : 'N/A'}% similarity
            </p>
          </div>
        </div>
        <CheckCircle2
          className={`w-5 h-5 transition-transform ${
            isExpanded ? 'text-primary-600 rotate-180' : 'text-gray-400'
          }`}
        />
      </button>
      {isExpanded && (
        <div className="px-4 py-3 bg-white border-t border-gray-200">
          <p className="text-sm text-gray-700 whitespace-pre-wrap">{chunk.text}</p>
        </div>
      )}
    </div>
  );
}


