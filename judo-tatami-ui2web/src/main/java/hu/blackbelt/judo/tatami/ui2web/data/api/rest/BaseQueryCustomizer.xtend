package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class BaseQueryCustomizer extends FileWriter {
    
    new (String path, String filenamePattern) {
        super(path, filenamePattern)
        
        setContents()
    }
    
    private def setContents () {
        this.contents = 
            '''
            import { Seek } from './Seek';
            import { JudoStored } from './JudoStored';
            import { OrderingType } from './OrderingType';
            
            export interface QueryCustomizer<T> {
                _mask?: string;
                _seek?: Seek<Partial<JudoStored<T>>>;
                _orderBy?: Array<OrderingType>;
            }
            '''
    }
    
    def write(List<String> collector) {
        super.write("QueryCustomizer", collector)
    }
}
