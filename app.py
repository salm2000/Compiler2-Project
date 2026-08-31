from flask import Flask, render_template, request, redirect, url_for, flash, jsonify
import subprocess
import os
import json
import tempfile
from datetime import datetime

app = Flask(__name__)
app.secret_key = 'your-secret-key-here'  # تغيير هذا في الإنتاج

# مسار المترجم Java
COMPILER_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)))
ANTLR_JAR = r"C:\antlr\lib\antlr-4.13.2-complete.jar"
JAVA_CLASSPATH = f"{ANTLR_JAR};{COMPILER_PATH}\\out;{COMPILER_PATH}\\gen;{COMPILER_PATH}\\src"

# قائمة المنتجات (في الإنتاج يجب استخدام قاعدة بيانات)
products = []
# عداد مستقل للمعرفات - يضمن عدم تكرار الـ ID بعد الحذف
next_product_id = 1


def compile_project():
    """
    تجميع المشروع Java قبل التشغيل
    يستخدم build.bat للتجميع
    """
    try:
        build_bat = os.path.join(COMPILER_PATH, 'build.bat')
        if not os.path.exists(build_bat):
            return {
                'success': False,
                'error': 'ملف build.bat غير موجود'
            }

        # تشغيل build.bat
        result = subprocess.run(
            [build_bat],
            capture_output=True,
            text=True,
            encoding='utf-8',
            cwd=COMPILER_PATH,
            timeout=60,
            shell=True
        )

        # التحقق من نجاح التجميع
        main_class = os.path.join(COMPILER_PATH, 'out', 'Main.class')
        if result.returncode == 0 and os.path.exists(main_class):
            return {'success': True}
        else:
            return {
                'success': False,
                'error': f'فشل التجميع: {result.stderr or result.stdout}'
            }

    except subprocess.TimeoutExpired:
        return {
            'success': False,
            'error': 'Timeout: التجميع استغرق وقتاً طويلاً'
        }
    except Exception as e:
        return {
            'success': False,
            'error': f'خطأ في التجميع: {str(e)}'
        }


def run_compiler(language, file_path):
    """
    تشغيل المترجم Java وتحليل الملف
    يضمن التجميع قبل التشغيل
    """
    # التحقق من وجود ملفات .class أو تجميع المشروع
    main_class = os.path.join(COMPILER_PATH, 'out', 'Main.class')
    if not os.path.exists(main_class):
        print("ملفات .class غير موجودة، جاري التجميع...")
        compile_result = compile_project()
        if not compile_result['success']:
            return {
                'success': False,
                'output': '',
                'error': f'فشل التجميع: {compile_result.get("error", "خطأ غير معروف")}'
            }

    try:
        cmd = [
            'java',
            '-cp',
            JAVA_CLASSPATH,
            'Main',
            language,
            file_path
        ]

        result = subprocess.run(
            cmd,
            capture_output=True,
            text=True,
            encoding='utf-8',
            cwd=COMPILER_PATH,
            timeout=10
        )

        return {
            'success': result.returncode == 0,
            'output': result.stdout,
            'error': result.stderr
        }
    except subprocess.TimeoutExpired:
        return {
            'success': False,
            'output': '',
            'error': 'Timeout: المترجم استغرق وقتاً طويلاً'
        }
    except Exception as e:
        return {
            'success': False,
            'output': '',
            'error': f'خطأ: {str(e)}'
        }


def create_product_file(product_data):
    """
    إنشاء ملف Product من بيانات المنتج
    """
    product_content = f"""product {{
  name = \"{product_data['name']}\"
  price = {product_data['price']}
  image = \"{product_data['image']}\"
  details = \"{product_data['details']}\"
}}
"""
    return product_content


def parse_compiler_output(output):
    """
    فصل مخرجات AST عن Symbol Table وتقرير التحليل الدلالي من ناتج المترجم.
    يُعيد ثلاثيًا: (ast_output, symbol_table_output, semantic_output)
    """
    symbol_table_marker  = "                    SYMBOL TABLE"
    semantic_marker      = "                    SEMANTIC ANALYSIS REPORT"

    ast_output      = ""
    symbol_table_output = ""
    semantic_output = ""

    # Locate sections
    st_index  = output.find(symbol_table_marker)
    sem_index = output.find(semantic_marker)

    if st_index > 0 and sem_index > st_index:
        # All three sections present: AST | SymbolTable | Semantic
        ast_output          = output[:st_index].strip()
        symbol_table_output = output[st_index:sem_index].strip()
        semantic_output     = output[sem_index:].strip()
    elif st_index > 0:
        # AST + SymbolTable only
        ast_output          = output[:st_index].strip()
        symbol_table_output = output[st_index:].strip()
    elif sem_index > 0:
        # AST + Semantic only (no symbol table)
        ast_output      = output[:sem_index].strip()
        semantic_output = output[sem_index:].strip()
    else:
        ast_output = output.strip()

    return ast_output, symbol_table_output, semantic_output


@app.route('/')
def index():
    """الصفحة الرئيسية - عرض قائمة المنتجات"""
    return render_template('products_list.html', products=products)


@app.route('/products')
def products_list():
    """عرض قائمة المنتجات"""
    return render_template('products_list.html', products=products)


@app.route('/products/add', methods=['GET', 'POST'])
def add_product():
    """إضافة منتج جديد"""
    if request.method == 'POST':
        name    = request.form.get('name',    '').strip()
        price   = request.form.get('price',   '').strip()
        image   = request.form.get('image',   '').strip()
        details = request.form.get('details', '').strip()

        if not name or not price or not image or not details:
            flash('يرجى ملء جميع الحقول', 'error')
            return render_template('add_product.html',
                                   form_data={'name': name, 'price': price,
                                              'image': image, 'details': details})

        try:
            price_float = float(price)
        except ValueError:
            flash('السعر يجب أن يكون رقماً', 'error')
            return render_template('add_product.html',
                                   form_data={'name': name, 'price': price,
                                              'image': image, 'details': details})

        global next_product_id
        product = {
            'id':         next_product_id,
            'name':       name,
            'price':      price_float,
            'image':      image,
            'details':    details,
            'created_at': datetime.now().strftime('%Y-%m-%d %H:%M:%S')
        }

        product_content = create_product_file(product)

        with tempfile.NamedTemporaryFile(mode='w', suffix='.txt',
                                         delete=False, encoding='utf-8') as f:
            f.write(product_content)
            temp_file = f.name

        try:
            result = run_compiler('product', temp_file)

            if result['success']:
                products.append(product)
                next_product_id += 1
                flash('تم إضافة المنتج بنجاح!', 'success')

                ast_output, symbol_table_output, semantic_output = parse_compiler_output(result['output'])
                product['compiler_output']      = ast_output
                product['symbol_table_output']  = symbol_table_output
                product['semantic_output']       = semantic_output
                product['compiler_error']        = result['error']

                return redirect(url_for('product_details', product_id=product['id']))
            else:
                flash('خطأ في تحليل المنتج بالمترجم: ' + result['error'], 'error')
                return render_template('add_product.html',
                                       form_data={'name': name, 'price': price,
                                                  'image': image, 'details': details})
        finally:
            if os.path.exists(temp_file):
                os.unlink(temp_file)

    return render_template('add_product.html')


@app.route('/products/<int:product_id>')
def product_details(product_id):
    """عرض تفاصيل منتج معين"""
    product = next((p for p in products if p['id'] == product_id), None)

    if not product:
        flash('المنتج غير موجود', 'error')
        return redirect(url_for('products_list'))

    if 'compiler_output' not in product:
        product_content = create_product_file(product)

        with tempfile.NamedTemporaryFile(mode='w', suffix='.txt',
                                         delete=False, encoding='utf-8') as f:
            f.write(product_content)
            temp_file = f.name

        try:
            result = run_compiler('product', temp_file)
            ast_output, symbol_table_output, semantic_output = parse_compiler_output(result['output'])
            product['compiler_output']     = ast_output
            product['symbol_table_output'] = symbol_table_output
            product['semantic_output']      = semantic_output
            product['compiler_error']       = result['error']
        finally:
            if os.path.exists(temp_file):
                os.unlink(temp_file)

    return render_template('product_details.html', product=product)


@app.route('/products/<int:product_id>/edit', methods=['GET', 'POST'])
def edit_product(product_id):
    """تعديل منتج موجود وإعادة تحليله بالمترجم"""
    product = next((p for p in products if p['id'] == product_id), None)

    if not product:
        flash('المنتج غير موجود', 'error')
        return redirect(url_for('products_list'))

    if request.method == 'POST':
        name    = request.form.get('name',    '').strip()
        price   = request.form.get('price',   '').strip()
        image   = request.form.get('image',   '').strip()
        details = request.form.get('details', '').strip()

        # التحقق من البيانات
        if not name or not price or not image or not details:
            flash('يرجى ملء جميع الحقول', 'error')
            return render_template('edit_product.html', product=product,
                                   form_data={'name': name, 'price': price,
                                              'image': image, 'details': details})

        try:
            price_float = float(price)
        except ValueError:
            flash('السعر يجب أن يكون رقماً', 'error')
            return render_template('edit_product.html', product=product,
                                   form_data={'name': name, 'price': price,
                                              'image': image, 'details': details})

        # بناء بيانات مؤقتة لتشغيل المترجم عليها قبل حفظ التعديلات
        updated_data = {
            'id':      product['id'],
            'name':    name,
            'price':   price_float,
            'image':   image,
            'details': details,
        }
        product_content = create_product_file(updated_data)

        with tempfile.NamedTemporaryFile(mode='w', suffix='.txt',
                                         delete=False, encoding='utf-8') as f:
            f.write(product_content)
            temp_file = f.name

        try:
            result = run_compiler('product', temp_file)

            if result['success']:
                # تحديث المنتج في مكانه مع الحفاظ على id و created_at
                product['name']       = name
                product['price']      = price_float
                product['image']      = image
                product['details']    = details
                product['updated_at'] = datetime.now().strftime('%Y-%m-%d %H:%M:%S')

                # إعادة تحليل المخرجات وتحديث نتائج المترجم
                ast_output, symbol_table_output, semantic_output = parse_compiler_output(result['output'])
                product['compiler_output']     = ast_output
                product['symbol_table_output'] = symbol_table_output
                product['semantic_output']     = semantic_output
                product['compiler_error']       = result['error']

                flash(f'تم تحديث المنتج "{name}" بنجاح وإعادة تحليله!', 'success')
                return redirect(url_for('product_details', product_id=product_id))
            else:
                flash('خطأ في تحليل البيانات المحدَّثة بالمترجم: ' + result['error'], 'error')
                return render_template('edit_product.html', product=product,
                                       form_data={'name': name, 'price': price,
                                                  'image': image, 'details': details})
        finally:
            if os.path.exists(temp_file):
                os.unlink(temp_file)

    return render_template('edit_product.html', product=product)


@app.route('/products/<int:product_id>/delete', methods=['POST'])
def delete_product(product_id):
    """حذف منتج معين"""
    global products

    product = next((p for p in products if p['id'] == product_id), None)

    if not product:
        flash('المنتج غير موجود', 'error')
        return redirect(url_for('products_list'))

    product_name = product['name']
    products = [p for p in products if p['id'] != product_id]

    flash(f'تم حذف المنتج "{product_name}" بنجاح', 'success')
    return redirect(url_for('products_list'))


@app.route('/api/products', methods=['GET'])
def api_products():
    """API للحصول على قائمة المنتجات"""
    return jsonify(products)


@app.route('/api/products/<int:product_id>', methods=['GET'])
def api_product_details(product_id):
    """API للحصول على تفاصيل منتج"""
    product = next((p for p in products if p['id'] == product_id), None)
    if not product:
        return jsonify({'error': 'Product not found'}), 404
    return jsonify(product)


if __name__ == '__main__':
    print("=" * 60)
    print("Flask Application for Compiler Testing")
    print("=" * 60)
    print(f"Compiler Path: {COMPILER_PATH}")
    print(f"Java Classpath: {JAVA_CLASSPATH}")
    print("=" * 60)
    print("\nStarting Flask server...")
    print("Access the application at: http://127.0.0.1:5000")
    print("\nAvailable routes:")
    print("  - /                      : عرض قائمة المنتجات")
    print("  - /products              : عرض قائمة المنتجات")
    print("  - /products/add          : إضافة منتج جديد")
    print("  - /products/<id>         : عرض تفاصيل منتج")
    print("  - /products/<id>/edit    : تعديل منتج")
    print("  - /products/<id>/delete  : حذف منتج")
    print("\nPress CTRL+C to stop the server")
    print("=" * 60)

    app.run(debug=True, host='127.0.0.1', port=5000)