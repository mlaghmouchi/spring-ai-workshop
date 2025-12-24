# Quick Start Guide

## Prerequisites

- Node.js 18+ installed
- Backend API running (see backend README)

## Setup

1. **Install dependencies:**
   ```bash
   cd rag-kb-explorer-frontend
   npm install
   ```

2. **Configure API URL (optional):**
   ```bash
   cp .env.example .env
   # Edit .env and set VITE_API_URL if needed
   ```

3. **Start development server:**
   ```bash
   npm run dev
   ```

4. **Open browser:**
   Navigate to `http://localhost:3000`

## Usage Flow

1. **Upload Documents:**
   - Go to "Upload" tab
   - Select a PDF, Markdown, or text file
   - Click "Upload Document"
   - Wait for processing

2. **Query Documents:**
   - Go to "Query" tab
   - Select framework (Spring AI or LangChain4j)
   - Enter your question
   - Click "Ask"
   - View results with retrieved chunks

3. **Compare Frameworks:**
   - Go to "Compare" tab
   - Enter your question
   - Click "Compare"
   - View side-by-side results and metrics

## Troubleshooting

### Backend Connection Issues

- Ensure backend is running on `http://localhost:8080`
- Check CORS configuration in backend
- Verify API endpoints are accessible

### Build Issues

- Clear cache: `rm -rf node_modules .vite`
- Reinstall: `npm install`
- Check Node version: `node --version` (should be 18+)

