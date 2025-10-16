import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { StatusComponent } from './status.component';
import { StatusService } from './status.service';

@NgModule({
    declarations: [StatusComponent],
    imports: [CommonModule],
    providers: [StatusService],
    exports: [StatusComponent]
})
export class StatusModule {}
