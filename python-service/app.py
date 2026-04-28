#!/usr/bin/env python
# -*- coding: utf-8 -*-

from flask import Flask, request, jsonify
from flask_cors import CORS
import jieba
import jieba.analyse
from snownlp import SnowNLP
import re

app = Flask(__name__)
CORS(app)

CATEGORY_KEYWORDS = {
    'academic': ['学习', '成绩', '考试', '作业', '课程', '学业', '知识', '课本', '考试', '测验', 
                 '作业', '练习', '复习', '预习', '听课', '笔记', '论文', '报告', '研究', '实验'],
    'moral': ['品德', '道德', '德育', '文明', '礼貌', '尊敬', '团结', '友爱', '诚实', '守信',
              '帮助', '公益', '爱心', '感恩', '责任', '纪律', '规则', '尊重', '正直', '善良'],
    'art': ['艺术', '绘画', '美术', '音乐', '歌唱', '舞蹈', '书法', '摄影', '设计', '创意',
            '美学', '审美', '欣赏', '创作', '表演', '作品', '展览', '艺术节', '手工', '制作'],
    'sports': ['体育', '运动', '跑步', '篮球', '足球', '游泳', '健身', '锻炼', '比赛', '运动会',
               '田径', '球类', '体操', '武术', '瑜伽', '跳绳', '跳远', '跳高', '投掷', '球类'],
    'social': ['实践', '社会', '社区', '服务', '志愿者', '活动', '体验', '实习', '参观', '交流',
               '合作', '团队', '项目', '调研', '调查', '访问', '义卖', '环保', '公益', '劳动'],
    'other': ['其他', '综合', '个人', '成长', '记录', '档案', '材料', '证明', '荣誉', '奖励']
}

SENTIMENT_KEYWORDS = {
    'positive': ['优秀', '出色', '卓越', '优秀', '良好', '棒', '好', '强', '赞', '表扬',
                 '鼓励', '进步', '提升', '努力', '认真', '勤奋', '刻苦', '聪明', '机灵',
                 '优秀', '杰出', '非凡', '精彩', '完美', '满意', '肯定', '认可', '赞赏'],
    'negative': ['差', '不好', '弱', '低', '不足', '欠缺', '缺乏', '需要改进', '需努力',
                 '落后', '退步', '下降', '恶化', '糟糕', '失望', '不满意', '批评', '指责'],
    'neutral': ['一般', '普通', '中等', '正常', '标准', '平均', '常规', '稳定', '持平',
                '维持', '保持', '不变', '尚可', '还可以', '过得去']
}

def load_stopwords():
    stopwords = set()
    default_stopwords = [
        '的', '了', '是', '在', '我', '有', '和', '就', '不', '人', '都', '一', '一个',
        '上', '也', '很', '到', '说', '要', '去', '你', '会', '着', '没有', '看', '好',
        '自己', '这', '那', '她', '他', '它', '们', '这个', '那个', '什么', '怎么', '为什么',
        '哪', '哪里', '谁', '多少', '几', '啊', '吧', '呢', '吗', '呀', '哦', '嗯', '哈',
        '与', '或', '但', '而', '如果', '因为', '所以', '虽然', '但是', '然而', '不过',
        '可以', '能够', '可能', '应该', '必须', '需要', '想', '要', '希望', '愿意',
        '从', '向', '往', '朝', '到', '在', '于', '对', '对于', '关于', '跟', '和',
        '把', '被', '让', '给', '叫', '使', '令', '派', '请', '让'
    ]
    stopwords.update(default_stopwords)
    return stopwords

stopwords = load_stopwords()

def classify_by_keywords(text, category_keywords):
    if not text:
        return 'other'
    
    words = set(jieba.lcut(text))
    scores = {}
    
    for category, keywords in category_keywords.items():
        match_count = sum(1 for kw in keywords if kw in words)
        scores[category] = match_count
    
    max_score = max(scores.values()) if scores else 0
    
    if max_score == 0:
        return 'other'
    
    best_category = max(scores, key=scores.get)
    return best_category

def extract_keywords(text, topK=10):
    if not text or len(text.strip()) == 0:
        return []
    
    try:
        keywords = jieba.analyse.extract_tags(
            text,
            topK=topK,
            withWeight=False,
            allowPOS=('n', 'v', 'a', 'ad', 'vd', 'vn')
        )
        return keywords
    except Exception as e:
        print(f"Keyword extraction error: {e}")
        words = jieba.lcut(text)
        filtered = [w for w in words if w not in stopwords and len(w) > 1]
        return filtered[:topK]

def analyze_sentiment_snownlp(text):
    if not text or len(text.strip()) == 0:
        return 'neutral'
    
    try:
        s = SnowNLP(text)
        score = s.sentiments
        
        if score > 0.6:
            return 'positive'
        elif score < 0.4:
            return 'negative'
        else:
            return 'neutral'
    except Exception as e:
        print(f"Sentiment analysis error: {e}")
        return 'neutral'

def analyze_sentiment_keywords(text):
    if not text:
        return 'neutral'
    
    words = set(jieba.lcut(text))
    
    positive_count = sum(1 for kw in SENTIMENT_KEYWORDS['positive'] if kw in words)
    negative_count = sum(1 for kw in SENTIMENT_KEYWORDS['negative'] if kw in words)
    neutral_count = sum(1 for kw in SENTIMENT_KEYWORDS['neutral'] if kw in words)
    
    if positive_count > negative_count:
        return 'positive'
    elif negative_count > positive_count:
        return 'negative'
    else:
        return 'neutral'

@app.route('/')
def index():
    return jsonify({
        'name': 'Student Portfolio NLP Service',
        'version': '1.0.0',
        'endpoints': {
            'classify': '/api/nlp/classify (POST)',
            'keywords': '/api/nlp/keywords (POST)',
            'sentiment': '/api/nlp/sentiment (POST)',
            'analyze': '/api/nlp/analyze (POST)'
        }
    })

@app.route('/api/nlp/classify', methods=['POST'])
def classify_text():
    try:
        data = request.get_json()
        if not data or 'text' not in data:
            return jsonify({
                'code': 400,
                'message': 'Missing text parameter',
                'data': None
            }), 400
        
        text = data.get('text', '')
        category = classify_by_keywords(text, CATEGORY_KEYWORDS)
        
        category_names = {
            'academic': '学业',
            'moral': '德育',
            'art': '艺术',
            'sports': '体育',
            'social': '社会实践',
            'other': '其他'
        }
        
        return jsonify({
            'code': 200,
            'message': 'success',
            'data': {
                'category': category,
                'category_name': category_names.get(category, '其他'),
                'text_length': len(text)
            }
        })
    except Exception as e:
        return jsonify({
            'code': 500,
            'message': str(e),
            'data': None
        }), 500

@app.route('/api/nlp/keywords', methods=['POST'])
def get_keywords():
    try:
        data = request.get_json()
        if not data or 'text' not in data:
            return jsonify({
                'code': 400,
                'message': 'Missing text parameter',
                'data': None
            }), 400
        
        text = data.get('text', '')
        topK = data.get('topK', 10)
        
        keywords = extract_keywords(text, topK)
        
        return jsonify({
            'code': 200,
            'message': 'success',
            'data': {
                'keywords': keywords,
                'count': len(keywords)
            }
        })
    except Exception as e:
        return jsonify({
            'code': 500,
            'message': str(e),
            'data': None
        }), 500

@app.route('/api/nlp/sentiment', methods=['POST'])
def analyze_sentiment():
    try:
        data = request.get_json()
        if not data or 'text' not in data:
            return jsonify({
                'code': 400,
                'message': 'Missing text parameter',
                'data': None
            }), 400
        
        text = data.get('text', '')
        
        sentiment_snownlp = analyze_sentiment_snownlp(text)
        sentiment_keywords = analyze_sentiment_keywords(text)
        
        if sentiment_snownlp == sentiment_keywords:
            final_sentiment = sentiment_snownlp
        else:
            if sentiment_snownlp != 'neutral':
                final_sentiment = sentiment_snownlp
            else:
                final_sentiment = sentiment_keywords
        
        sentiment_names = {
            'positive': '正面',
            'negative': '负面',
            'neutral': '中性'
        }
        
        return jsonify({
            'code': 200,
            'message': 'success',
            'data': {
                'sentiment': final_sentiment,
                'sentiment_name': sentiment_names.get(final_sentiment, '中性'),
                'snownlp_sentiment': sentiment_snownlp,
                'keywords_sentiment': sentiment_keywords
            }
        })
    except Exception as e:
        return jsonify({
            'code': 500,
            'message': str(e),
            'data': None
        }), 500

@app.route('/api/nlp/analyze', methods=['POST'])
def full_analysis():
    try:
        data = request.get_json()
        if not data or 'text' not in data:
            return jsonify({
                'code': 400,
                'message': 'Missing text parameter',
                'data': None
            }), 400
        
        text = data.get('text', '')
        topK = data.get('topK', 10)
        
        category = classify_by_keywords(text, CATEGORY_KEYWORDS)
        keywords = extract_keywords(text, topK)
        sentiment = analyze_sentiment_snownlp(text)
        
        category_names = {
            'academic': '学业',
            'moral': '德育',
            'art': '艺术',
            'sports': '体育',
            'social': '社会实践',
            'other': '其他'
        }
        
        sentiment_names = {
            'positive': '正面',
            'negative': '负面',
            'neutral': '中性'
        }
        
        return jsonify({
            'code': 200,
            'message': 'success',
            'data': {
                'category': category,
                'category_name': category_names.get(category, '其他'),
                'keywords': keywords,
                'keywords_count': len(keywords),
                'sentiment': sentiment,
                'sentiment_name': sentiment_names.get(sentiment, '中性'),
                'text_length': len(text),
                'word_count': len([w for w in jieba.lcut(text) if w not in stopwords and len(w.strip()) > 0])
            }
        })
    except Exception as e:
        return jsonify({
            'code': 500,
            'message': str(e),
            'data': None
        }), 500

@app.route('/api/nlp/batch', methods=['POST'])
def batch_analysis():
    try:
        data = request.get_json()
        if not data or 'texts' not in data:
            return jsonify({
                'code': 400,
                'message': 'Missing texts parameter',
                'data': None
            }), 400
        
        texts = data.get('texts', [])
        results = []
        
        for text in texts:
            category = classify_by_keywords(text, CATEGORY_KEYWORDS)
            keywords = extract_keywords(text, 5)
            sentiment = analyze_sentiment_snownlp(text)
            
            results.append({
                'text': text,
                'category': category,
                'keywords': keywords,
                'sentiment': sentiment
            })
        
        return jsonify({
            'code': 200,
            'message': 'success',
            'data': {
                'results': results,
                'total': len(results)
            }
        })
    except Exception as e:
        return jsonify({
            'code': 500,
            'message': str(e),
            'data': None
        }), 500

@app.route('/api/nlp/categories', methods=['GET'])
def get_categories():
    return jsonify({
        'code': 200,
        'message': 'success',
        'data': {
            'categories': {
                'academic': '学业',
                'moral': '德育',
                'art': '艺术',
                'sports': '体育',
                'social': '社会实践',
                'other': '其他'
            },
            'category_keywords': CATEGORY_KEYWORDS
        }
    })

@app.route('/api/nlp/health', methods=['GET'])
def health_check():
    return jsonify({
        'code': 200,
        'message': 'Healthy',
        'data': {
            'status': 'running',
            'services': {
                'jieba': 'available',
                'snownlp': 'available'
            }
        }
    })

if __name__ == '__main__':
    print("=" * 50)
    print("Student Portfolio NLP Service")
    print("=" * 50)
    print("\nAvailable endpoints:")
    print("  GET  /                      - Service info")
    print("  POST /api/nlp/classify      - Text classification")
    print("  POST /api/nlp/keywords      - Keyword extraction")
    print("  POST /api/nlp/sentiment     - Sentiment analysis")
    print("  POST /api/nlp/analyze       - Full NLP analysis")
    print("  POST /api/nlp/batch         - Batch analysis")
    print("  GET  /api/nlp/categories    - Get categories")
    print("  GET  /api/nlp/health        - Health check")
    print("\nStarting server on http://localhost:5000")
    print("=" * 50)
    
    app.run(
        host='0.0.0.0',
        port=5000,
        debug=True,
        threaded=True
    )
