#include<fstream>
#include<vector>
#include<string>

using namespace std;

class BitWriter {
    public:
    BitWriter(string filename) {
        output = ofstream(filename);
        
    }
    ~BitWriter() {
        if (bufferCounter > 0) {
            output<<buffer;
        }
        output.close();
    }
    void writeBits(vector<bool> input) {
        for (bool b : input) {
            buffer = (unsigned char)(buffer<<1);
            buffer += b ? 1 : 0;
            bufferCounter++;
            if (bufferCounter == 8) {
                output<<buffer;
                buffer = 0;
            }
        }
    }
    void writeChar(char symbol) {
        for (int i = 0; i < 8; i++) {
            buffer = (buffer <<1) + ((unsigned char)(symbol & 0x80) == 0x80 ? 1 : 0);
            bufferCounter++;
            if (bufferCounter == 8) {
                bufferCounter = 0;
                output<<buffer;
                buffer = 0;
            }
        }
    }
    private:
        ofstream output;
        unsigned char bufferCounter = 0;
        unsigned char buffer = 0;
};

