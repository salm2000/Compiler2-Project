package symbol;

/**
 * يمثل رمز واحد في جدول الرموز
 */
public class Symbol {
    private String name;           // اسم الرمز
    private SymbolType type;       // نوع الرمز
    private String dataType;       // نوع البيانات (int, String, etc.)
    private int lineNumber;        // رقم السطر الذي تم تعريفه فيه
    private Object value;          // القيمة (اختياري)
    private int scopeLevel;        // مستوى الـ scope

    public Symbol(String name, SymbolType type, String dataType, int lineNumber) {
        this.name = name;
        this.type = type;
        this.dataType = dataType;
        this.lineNumber = lineNumber;
        this.scopeLevel = 0;
        this.value = null;
    }

    public Symbol(String name, SymbolType type, String dataType, int lineNumber, int scopeLevel) {
        this.name = name;
        this.type = type;
        this.dataType = dataType;
        this.lineNumber = lineNumber;
        this.scopeLevel = scopeLevel;
        this.value = null;
    }

    // Getters
    public String getName() {
        return name;
    }

    public SymbolType getType() {
        return type;
    }

    public String getDataType() {
        return dataType;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public Object getValue() {
        return value;
    }

    public int getScopeLevel() {
        return scopeLevel;
    }

    // Setters
    public void setValue(Object value) {
        this.value = value;
    }

    public void setScopeLevel(int scopeLevel) {
        this.scopeLevel = scopeLevel;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    @Override
    public String toString() {
        return String.format("Symbol{name='%s', type=%s, dataType='%s', line=%d, scope=%d, value=%s}",
                name, type, dataType, lineNumber, scopeLevel, value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Symbol symbol = (Symbol) obj;
        return name.equals(symbol.name) && scopeLevel == symbol.scopeLevel;
    }

    @Override
    public int hashCode() {
        return name.hashCode() * 31 + scopeLevel;
    }
}

