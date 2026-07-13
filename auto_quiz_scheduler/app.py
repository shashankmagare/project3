import sqlite3
import os
import random
from datetime import datetime, timedelta
from flask import Flask, render_template, request, redirect, url_for, session, flash, g
from functools import wraps

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DB_NAME = os.environ.get(
    'DATABASE_PATH',
    os.path.join('/tmp', 'quiz_system.db') if os.environ.get('VERCEL') else os.path.join(BASE_DIR, 'quiz_system.db')
)

app = Flask(__name__)
app.secret_key = os.environ.get('SECRET_KEY', 'dev-secret-key')

def get_db():
    conn = sqlite3.connect(DB_NAME)
    conn.row_factory = sqlite3.Row
    return conn

def init_db():
    if not os.path.exists(DB_NAME):
        conn = get_db()
        cursor = conn.cursor()
        
        cursor.execute('''
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                role TEXT NOT NULL
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject TEXT NOT NULL,
                question_text TEXT NOT NULL,
                option_a TEXT NOT NULL,
                option_b TEXT NOT NULL,
                option_c TEXT NOT NULL,
                option_d TEXT NOT NULL,
                correct_answer TEXT NOT NULL,
                difficulty TEXT NOT NULL
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE quizzes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                week_no INTEGER NOT NULL,
                start_date DATE NOT NULL
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE quiz_questions (
                quiz_id INTEGER,
                question_id INTEGER,
                FOREIGN KEY(quiz_id) REFERENCES quizzes(id),
                FOREIGN KEY(question_id) REFERENCES questions(id)
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                quiz_id INTEGER,
                score INTEGER,
                max_score INTEGER,
                attempt_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(user_id) REFERENCES users(id),
                FOREIGN KEY(quiz_id) REFERENCES quizzes(id)
            )
        ''')

        # Insert sample users
        cursor.execute("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)",
                       ('Prof. Smith', 'faculty@example.com', 'faculty123', 'faculty'))
        cursor.execute("INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)",
                       ('John Doe', 'student@example.com', 'student123', 'student'))
        
        # Insert sample questions
        sample_questions = [
            ('Python', 'What is the output of print(2 ** 3)?', '6', '8', '9', 'None', 'B', 'Easy'),
            ('Python', 'Which keyword is used for function?', 'define', 'fun', 'def', 'function', 'C', 'Easy'),
            ('Python', 'Is Python case sensitive?', 'Yes', 'No', 'Machine dependent', 'None', 'A', 'Easy'),
            ('Web Dev', 'What does HTML stand for?', 'Hyper Text Markup Language', 'High Text Markup Language', 'Hyper Tabular Markup Language', 'None of these', 'A', 'Easy'),
            ('Web Dev', 'Which tag is used for linking?', '<a>', '<link>', '<href>', '<src>', 'A', 'Easy'),
        ]
        cursor.executemany('''
            INSERT INTO questions (subject, question_text, option_a, option_b, option_c, option_d, correct_answer, difficulty)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        ''', sample_questions)
        
        conn.commit()
        conn.close()

# Initialize DB at startup
init_db()

def login_required(f):
    @wraps(f)
    def decorated_function(*args, **kwargs):
        # We handle login enforcement in role_required now
        return f(*args, **kwargs)
    return decorated_function

def role_required(role):
    def decorator(f):
        @wraps(f)
        def decorated_function(*args, **kwargs):
            if role not in session:
                flash(f"Please log in as {role} first.", "warning")
                return redirect(url_for('login'))
            
            g.user_id = session[role]['id']
            g.name = session[role]['name']
            g.role = role
            return f(*args, **kwargs)
        return decorated_function
    return decorator

@app.route('/')
def index():
    if 'faculty' in session:
        return redirect(url_for('faculty_dashboard'))
    elif 'student' in session:
        return redirect(url_for('student_dashboard'))
    return redirect(url_for('login'))

@app.route('/login', methods=['GET', 'POST'])
def login():
    if request.method == 'POST':
        email = request.form['email']
        password = request.form['password']
        conn = get_db()
        user = conn.execute("SELECT * FROM users WHERE email=? AND password=?", (email, password)).fetchone()
        conn.close()
        
        if user:
            role = user['role']
            session[role] = {
                'id': user['id'],
                'name': user['name']
            }
            if role == 'faculty':
                return redirect(url_for('faculty_dashboard'))
            else:
                return redirect(url_for('student_dashboard'))
        else:
            flash("Invalid credentials", "danger")
    return render_template('login.html')

@app.route('/logout')
def logout():
    session.clear()
    flash("Logged out successfully.", "success")
    return redirect(url_for('login'))

@app.route('/faculty_dashboard')
@login_required
@role_required('faculty')
def faculty_dashboard():
    return render_template('faculty_dashboard.html')

@app.route('/add_question', methods=['GET', 'POST'])
@login_required
@role_required('faculty')
def add_question():
    if request.method == 'POST':
        subject = request.form['subject']
        question_text = request.form['question_text']
        opt_a = request.form['option_a']
        opt_b = request.form['option_b']
        opt_c = request.form['option_c']
        opt_d = request.form['option_d']
        correct = request.form['correct_answer']
        difficulty = request.form['difficulty']
        
        conn = get_db()
        conn.execute('''
            INSERT INTO questions (subject, question_text, option_a, option_b, option_c, option_d, correct_answer, difficulty)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        ''', (subject, question_text, opt_a, opt_b, opt_c, opt_d, correct, difficulty))
        conn.commit()
        conn.close()
        flash("Question added successfully!", "success")
        return redirect(url_for('view_questions'))
    return render_template('add_question.html')

@app.route('/view_questions')
@login_required
@role_required('faculty')
def view_questions():
    conn = get_db()
    questions = conn.execute("SELECT * FROM questions ORDER BY id DESC").fetchall()
    conn.close()
    return render_template('view_questions.html', questions=questions)

@app.route('/schedule', methods=['GET', 'POST'])
@login_required
@role_required('faculty')
def schedule():
    if request.method == 'POST':
        start_date_str = request.form['start_date']
        num_weeks = int(request.form['num_weeks'])
        q_per_quiz = int(request.form['q_per_quiz'])
        
        start_date = datetime.strptime(start_date_str, '%Y-%m-%d')
        
        conn = get_db()
        # Clear old schedules if generating new
        conn.execute("DELETE FROM quizzes")
        conn.execute("DELETE FROM quiz_questions")
        
        questions = conn.execute("SELECT id FROM questions").fetchall()
        all_q_ids = [q['id'] for q in questions]
        
        if len(all_q_ids) < q_per_quiz:
            flash(f"Not enough questions in bank! Have {len(all_q_ids)}, need {q_per_quiz}", "danger")
            return redirect(url_for('schedule'))
            
        for week in range(1, num_weeks + 1):
            quiz_date = start_date + timedelta(weeks=week-1)
            cursor = conn.execute("INSERT INTO quizzes (week_no, start_date) VALUES (?, ?)", 
                                  (week, quiz_date.strftime('%Y-%m-%d')))
            quiz_id = cursor.lastrowid
            
            selected_qs = random.sample(all_q_ids, q_per_quiz)
            for qid in selected_qs:
                conn.execute("INSERT INTO quiz_questions (quiz_id, question_id) VALUES (?, ?)", (quiz_id, qid))
                
        conn.commit()
        conn.close()
        flash("Schedule created successfully!", "success")
        return redirect(url_for('faculty_dashboard'))
        
    return render_template('schedule.html')

@app.route('/results')
@login_required
@role_required('faculty')
def results():
    conn = get_db()
    students = conn.execute("SELECT * FROM users WHERE role='student'").fetchall()
    quizzes = conn.execute("SELECT * FROM quizzes ORDER BY week_no").fetchall()
    
    results_data = []
    for s in students:
        student_data = {'name': s['name'], 'scores': {}}
        total_score = 0
        total_max_score = 0
        for q in quizzes:
            attempt = conn.execute("SELECT * FROM attempts WHERE user_id=? AND quiz_id=?", (s['id'], q['id'])).fetchone()
            if attempt:
                student_data['scores'][q['week_no']] = f"{attempt['score']}/{attempt['max_score']}"
                total_score += attempt['score']
                total_max_score += attempt['max_score']
            else:
                student_data['scores'][q['week_no']] = "N/A"
        
        if total_max_score > 0:
            avg = (total_score / total_max_score) * 100
            student_data['average'] = round(avg, 2)
            student_data['internal_marks'] = round((avg / 100) * 20, 2) # Assuming 20 is max internal marks
        else:
            student_data['average'] = 0
            student_data['internal_marks'] = 0
            
        results_data.append(student_data)
    conn.close()
    return render_template('results.html', results=results_data, quizzes=quizzes)

@app.route('/student_dashboard')
@login_required
@role_required('student')
def student_dashboard():
    conn = get_db()
    quizzes = conn.execute("SELECT * FROM quizzes ORDER BY week_no").fetchall()
    
    quiz_data = []
    for q in quizzes:
        attempt = conn.execute("SELECT score, max_score FROM attempts WHERE user_id=? AND quiz_id=?", 
                               (g.user_id, q['id'])).fetchone()
        quiz_data.append({
            'quiz': q,
            'attempt': attempt
        })
    conn.close()
    return render_template('student_dashboard.html', quiz_data=quiz_data)

@app.route('/take_quiz/<int:quiz_id>', methods=['GET', 'POST'])
@login_required
@role_required('student')
def take_quiz(quiz_id):
    conn = get_db()
    attempt = conn.execute("SELECT * FROM attempts WHERE user_id=? AND quiz_id=?", 
                           (g.user_id, quiz_id)).fetchone()
    if attempt:
        flash("You have already attempted this quiz.", "warning")
        return redirect(url_for('student_dashboard'))
        
    questions = conn.execute('''
        SELECT q.* FROM questions q 
        JOIN quiz_questions qq ON q.id = qq.question_id 
        WHERE qq.quiz_id = ?
    ''', (quiz_id,)).fetchall()
    
    if request.method == 'POST':
        score = 0
        for q in questions:
            selected = request.form.get(f'question_{q["id"]}')
            if selected == q['correct_answer']:
                score += 1
                
        conn.execute("INSERT INTO attempts (user_id, quiz_id, score, max_score) VALUES (?, ?, ?, ?)",
                     (g.user_id, quiz_id, score, len(questions)))
        conn.commit()
        conn.close()
        flash(f"Quiz submitted! Your score is {score}/{len(questions)}", "success")
        return redirect(url_for('student_dashboard'))
        
    conn.close()
    return render_template('take_quiz.html', quiz_id=quiz_id, questions=questions)

if __name__ == '__main__':
    app.run(debug=True)
